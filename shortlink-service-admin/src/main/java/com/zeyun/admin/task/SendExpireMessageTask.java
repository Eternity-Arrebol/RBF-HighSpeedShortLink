package com.zeyun.admin.task;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zeyun.admin.mq.producer.DelayUpdateProducer;
import com.zeyun.admin.service.LinkService;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dto.DelayUpdateDbDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class SendExpireMessageTask {

	private final LinkService linkService;
	private final DelayUpdateProducer delayUpdateProducer;
	// 获取系统默认时区
	private ZoneId zoneId = ZoneId.systemDefault();

	/**
	 * 扫描即将过期的短链
	 */
	@Scheduled(cron = "0/30 * * * * ?")
	public void scanWillExpireLinks() {
		System.out.println("------------task1------------");
		log.info("开始扫描即将过期的短链:" + LocalDateTime.now());
		// 即将到期的mq短链
		LambdaQueryWrapper<LinkDO> queryWrapper = Wrappers.lambdaQuery(LinkDO.class);
		queryWrapper.eq(LinkDO::getEnableStatus, 0)
				.eq(LinkDO::getValidDateType, 1)
				.eq(LinkDO::getDelFlag, 0)
				.eq(LinkDO::getVersion, 0)
				.le(LinkDO::getValidDate, LocalDateTime.now().plusDays(1))
				.last("LIMIT 1000");

		List<LinkDO> expireLinkList = linkService.list(queryWrapper);
		// 判断需要分别加入延迟的时间
		if (CollectionUtils.isEmpty(expireLinkList)) return;
		// 批量设置version
		expireLinkList.forEach(link -> link.setVersion(link.getVersion() + 1));
		try {
			boolean b = linkService.updateBatchById(expireLinkList);
			if(b){
				log.info("批量更新成功");
			}else{
				log.info("批量更新失败");
			}
		} catch (Exception e) {
			log.error("批量更新失败:{}", e.getMessage());
		}

		LocalDateTime now = LocalDateTime.now(zoneId);
		log.info("即将过期的短链数量={}", expireLinkList.size());
		expireLinkList.forEach(dto -> {
			// 计算延迟时间
			// 将 Instant 转换为 LocalDateTime
			Instant targetInstant = dto.getValidDate().toInstant();
			LocalDateTime targetDateTime = LocalDateTime.ofInstant(targetInstant, zoneId);

			// 现在可以安全比较
			Duration duration = Duration.between(now, targetDateTime);
			long delayMillis = duration.toMillis();
			DelayUpdateDbDTO bean = BeanUtil.toBean(dto, DelayUpdateDbDTO.class);
			log.info("即将过期的短链:{}", bean.getFullShortUrl());
			if (delayMillis < 0) {
				log.info("过期时间为负");
				return;
			}

			delayUpdateProducer.sendDelayUpdateDB(bean, delayMillis);
		});
		System.out.println("------------task2------------");

	}
}
