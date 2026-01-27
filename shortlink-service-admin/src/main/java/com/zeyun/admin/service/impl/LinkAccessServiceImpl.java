package com.zeyun.admin.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.admin.service.LinkAccessService;
import com.zeyun.common.biz.user.UserContext;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dao.entity.LinkAccessDO;
import com.zeyun.model.dao.mapper.LinkAccessIpMapper;
import com.zeyun.model.dao.mapper.LinkMapper;
import com.zeyun.model.dto.resp.StatsDashboardRespDTO;
import com.zeyun.model.dto.resp.StatsDayTrendRespDTO;
import com.zeyun.model.dto.resp.StatsHourCountRespDTO;
import com.zeyun.model.dto.resp.StatsNameValueRespDTO;
import com.zeyun.model.dto.resp.StatsTopLinkRespDTO;
import com.zeyun.model.dto.resp.StatsTodayChartsRespDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.zeyun.common.constant.RedisKeyConstant.STATS_DASHBOARD_KEY;

@Service
@RequiredArgsConstructor
public class LinkAccessServiceImpl
		extends ServiceImpl<LinkAccessIpMapper, LinkAccessDO>
		implements LinkAccessService {

	private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private static final ZoneId ZONE_ID = ZoneId.of("Asia/Shanghai");

	private final StringRedisTemplate stringRedisTemplate;
	private final LinkMapper linkMapper;

	@Override
	public StatsDashboardRespDTO dashboard(boolean refresh) {
		Long userId = UserContext.getUserId();
		LocalDate day = LocalDate.now(ZONE_ID);
		String dayStr = day.format(DAY_FORMATTER);
		String cacheKey = String.format(STATS_DASHBOARD_KEY, userId, dayStr);

		if (refresh) {
			stringRedisTemplate.delete(cacheKey);
		} else {
			String cached = stringRedisTemplate.opsForValue().get(cacheKey);
			if (cached != null && !cached.isBlank()) {
				return JSON.parseObject(cached, StatsDashboardRespDTO.class);
			}
		}

		Date now = new Date();
		Date startOfLast7Days = Date.from(day.minusDays(6).atStartOfDay(ZONE_ID).toInstant());
		Long totalLinks = linkMapper.selectCount(
				new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<LinkDO>()
						.eq(LinkDO::getUserId, userId)
		);
		Long totalPv = baseMapper.countTotalPv(userId);
		Long totalUv = baseMapper.countTotalUv(userId);

		List<StatsDayTrendRespDTO> last7Days = fillLast7Days(day, baseMapper.selectDayTrend(userId, startOfLast7Days, now));
		List<StatsNameValueRespDTO> timeSlotDistribution = buildTimeSlotDistribution(baseMapper.selectHourPvTotal(userId));
		List<StatsNameValueRespDTO> deviceDistribution = baseMapper.selectDeviceDistributionTotal(userId);
		List<StatsTopLinkRespDTO> topLinks = baseMapper.selectTopLinksTotal(userId, 5);
		List<StatsNameValueRespDTO> topIps = baseMapper.selectTopIpsTotal(userId, 10);

		StatsDashboardRespDTO result = StatsDashboardRespDTO.builder()
				.date(dayStr)
				.totalLinks(defaultLong(totalLinks))
				.totalPv(defaultLong(totalPv))
				.totalUv(defaultLong(totalUv))
				.last7Days(last7Days)
				.timeSlotDistribution(timeSlotDistribution)
				.deviceDistribution(deviceDistribution)
				.topLinks(topLinks)
				.topIps(topIps)
				.build();

		stringRedisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(result), 10, TimeUnit.MINUTES);
		return result;
	}

	@Override
	public StatsTodayChartsRespDTO todayCharts(String date, boolean refresh) {
		Long userId = UserContext.getUserId();
		LocalDate day = (date == null || date.isBlank()) ? LocalDate.now(ZONE_ID) : LocalDate.parse(date, DAY_FORMATTER);
		String dayStr = day.format(DAY_FORMATTER);

		Date startOfDay = Date.from(day.atStartOfDay(ZONE_ID).toInstant());
		Date startOfTomorrow = Date.from(day.plusDays(1).atStartOfDay(ZONE_ID).toInstant());

		List<StatsNameValueRespDTO> timeSlotDistribution = buildTimeSlotDistribution(baseMapper.selectHourPv(userId, startOfDay, startOfTomorrow));
		List<StatsNameValueRespDTO> deviceDistribution = baseMapper.selectDeviceDistribution(userId, startOfDay, startOfTomorrow);
		List<StatsNameValueRespDTO> topIps = baseMapper.selectTopIps(userId, startOfDay, startOfTomorrow, 10);

		return StatsTodayChartsRespDTO.builder()
				.date(dayStr)
				.topIps(topIps)
				.deviceDistribution(deviceDistribution)
				.timeSlotDistribution(timeSlotDistribution)
				.build();
	}

	private static Long defaultLong(Long value) {
		return value == null ? 0L : value;
	}

	private static List<StatsDayTrendRespDTO> fillLast7Days(LocalDate endDay, List<StatsDayTrendRespDTO> raw) {
		Map<String, StatsDayTrendRespDTO> dayMap = new HashMap<>();
		if (raw != null) {
			for (StatsDayTrendRespDTO each : raw) {
				if (each != null && each.getDay() != null) {
					dayMap.put(each.getDay(), each);
				}
			}
		}
		List<StatsDayTrendRespDTO> result = new ArrayList<>(7);
		for (int i = 6; i >= 0; i--) {
			LocalDate current = endDay.minusDays(i);
			String key = current.format(DAY_FORMATTER);
			StatsDayTrendRespDTO existed = dayMap.get(key);
			if (existed == null) {
				result.add(StatsDayTrendRespDTO.builder().day(key).pv(0L).uv(0L).build());
			} else {
				result.add(StatsDayTrendRespDTO.builder()
						.day(key)
						.pv(defaultLong(existed.getPv()))
						.uv(defaultLong(existed.getUv()))
						.build());
			}
		}
		return result;
	}

	private static List<StatsNameValueRespDTO> buildTimeSlotDistribution(List<StatsHourCountRespDTO> hourPv) {
		long[] buckets = new long[24];
		if (hourPv != null) {
			for (StatsHourCountRespDTO each : hourPv) {
				if (each == null || each.getHour() == null) {
					continue;
				}
				int hour = each.getHour();
				if (hour < 0 || hour > 23) {
					continue;
				}
				buckets[hour] = defaultLong(each.getPv());
			}
		}
		long a = sumRange(buckets, 0, 5);
		long b = sumRange(buckets, 6, 11);
		long c = sumRange(buckets, 12, 17);
		long d = sumRange(buckets, 18, 23);
		return List.of(
				StatsNameValueRespDTO.builder().name("0-6点").value(a).build(),
				StatsNameValueRespDTO.builder().name("6-12点").value(b).build(),
				StatsNameValueRespDTO.builder().name("12-18点").value(c).build(),
				StatsNameValueRespDTO.builder().name("18-24点").value(d).build()
		);
	}

	private static long sumRange(long[] buckets, int startInclusive, int endInclusive) {
		long sum = 0;
		for (int i = startInclusive; i <= endInclusive; i++) {
			sum += buckets[i];
		}
		return sum;
	}
}
