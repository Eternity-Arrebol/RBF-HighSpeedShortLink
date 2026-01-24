package com.zeyun.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.text.StrBuilder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.admin.service.LinkService;
import com.zeyun.common.biz.user.UserContext;
import com.zeyun.common.exception.ServiceException;
import com.zeyun.common.result.errorcode.BaseErrorCode;
import com.zeyun.common.util.HashUtil;
import com.zeyun.common.util.LinkUtil;
import com.zeyun.model.dao.entity.LinkAccessIpDO;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dao.mapper.LinkAccessIpMapper;
import com.zeyun.model.dao.mapper.LinkMapper;
import com.zeyun.model.dto.req.ShortLinkCreateReqDTO;
import com.zeyun.model.dto.req.ShortLinkUpdateReqDTO;
import com.zeyun.model.dto.resp.ShortLinkCreateRespDTO;
import com.zeyun.model.dto.resp.ShortLinkListRespDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import static com.zeyun.common.constant.RedisKeyConstant.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkServiceImpl extends ServiceImpl<LinkMapper, LinkDO> implements LinkService {

	private final StringRedisTemplate stringRedisTemplate;
	private final RedissonClient redissonClient;
	private final RBloomFilter<String> bloomFilter;
	private final LinkAccessIpMapper linkAccessIpMapper;

	@Value("${short-link.domain.default}")
	private String createShortLinkDefaultDomain;

	// @Transactional
	@Override
	public ShortLinkCreateRespDTO createShortUrl(ShortLinkCreateReqDTO requestParam) {
		// TODO: 2026/1/22 域名白名单校验
		String originUrl = requestParam.getOriginUrl();
		// !重点 短链接生成
		String shortLinkSuffix = generateSuffix(requestParam);
		// 拼接完整短链接
		String fullShortUrl = StrBuilder.create(createShortLinkDefaultDomain)
				.append("/")
				.append(shortLinkSuffix)
				.toString();
		LinkDO linkDO = LinkDO.builder()
				.userId(UserContext.getUserId())
				.domain(LinkUtil.extractDomain(requestParam.getOriginUrl()))
				.shortUri(shortLinkSuffix)
				.fullShortUrl(fullShortUrl)
				.originUrl(originUrl)
				.validDateType(requestParam.getValidDateType())
				.validDate(requestParam.getValidDate())
				.description(requestParam.getDescription())
				.enableStatus(0)
				.build();
		try {
			save(linkDO);
		} catch (DuplicateKeyException e) {
			// 首先判断是否存在布隆过滤器，如果不存在直接新增
			if (!bloomFilter.contains(fullShortUrl)) {
				bloomFilter.add(fullShortUrl);
			}
			throw new ServiceException(BaseErrorCode.REPEAT_GENERATE_LINKS);
		}
		// 设置到redis中，做缓存加速
		stringRedisTemplate.opsForValue().set(
				String.format(GOTO_SHORT_LINK_KEY, fullShortUrl),
				originUrl,
				LinkUtil.getLinkCacheValidTime(requestParam.getValidDate()), TimeUnit.MILLISECONDS
		);
		// 添加布隆过滤器
		bloomFilter.add(fullShortUrl);
		return ShortLinkCreateRespDTO.builder().fullShortUrl(fullShortUrl).originUrl(originUrl).build();
	}

	@Override
	public void updateShortUrl(ShortLinkUpdateReqDTO requestParam) {
		LambdaQueryWrapper<LinkDO> queryWrapper = Wrappers.lambdaQuery(LinkDO.class)
				.eq(LinkDO::getFullShortUrl, requestParam.getFullShortUrl())
				.eq(LinkDO::getUserId, UserContext.getUserId());
		LinkDO hasLinkDO = baseMapper.selectOne(queryWrapper);
		if (hasLinkDO == null) {
			throw new ServiceException(BaseErrorCode.NOT_EXIST_LINKS);
		}
		// 使用 LambdaUpdateWrapper 进行部分更新 (避免覆盖 clickNum 等统计字段)
		LambdaUpdateWrapper<LinkDO> updateWrapper = Wrappers.lambdaUpdate(LinkDO.class)
				.eq(LinkDO::getFullShortUrl, requestParam.getFullShortUrl())
				.eq(LinkDO::getUserId, UserContext.getUserId())
				.set(LinkDO::getOriginUrl, requestParam.getOriginUrl() != null ? requestParam.getOriginUrl() :
						hasLinkDO.getOriginUrl())
				.set(LinkDO::getDomain, LinkUtil.extractDomain(requestParam.getOriginUrl()))
				.set(LinkDO::getDescription, requestParam.getDescription() != null ? requestParam.getDescription() :
						hasLinkDO.getDescription());
		// 处理启用状态
		Integer newEnableStatus = requestParam.getEnableStatus() != null ? requestParam.getEnableStatus() :
				hasLinkDO.getEnableStatus();
		updateWrapper.set(LinkDO::getEnableStatus, newEnableStatus);
		// 处理有效期逻辑
		Integer newValidDateType = requestParam.getValidDateType() != null ? requestParam.getValidDateType() :
				hasLinkDO.getValidDateType();
		Date newValidDate = requestParam.getValidDate() != null ? requestParam.getValidDate() :
				hasLinkDO.getValidDate();
		// 0表示永久时，清空过期时间
		if (Integer.valueOf(0).equals(newValidDateType)) {
			newValidDate = null;
		}
		updateWrapper.set(LinkDO::getValidDateType, newValidDateType);
		updateWrapper.set(LinkDO::getValidDate, newValidDate);
		try {
			// 必须要插入对象，否则自动填充会失效
			baseMapper.update(LinkDO.builder().build(), updateWrapper);
		} catch (Exception e) {
			throw new ServiceException(BaseErrorCode.UNKNOWN_SERVER_ERROR);
		}
		// 同步更新 Redis 缓存
		// 注意：缓存操作即使失败也不应阻断主业务流程，但在高可用要求场景下可能需要重试机制或记录
		if (Integer.valueOf(1).equals(newEnableStatus)) {
			// 禁用，删除缓存
			stringRedisTemplate.delete(String.format(GOTO_SHORT_LINK_KEY, requestParam.getFullShortUrl()));
		} else {
			// 启用或未变，更新缓存
			stringRedisTemplate.opsForValue().set(
					String.format(GOTO_SHORT_LINK_KEY, requestParam.getFullShortUrl()),
					requestParam.getOriginUrl() != null ? requestParam.getOriginUrl() : hasLinkDO.getOriginUrl(),
					LinkUtil.getLinkCacheValidTime(newValidDate), TimeUnit.MILLISECONDS
			);
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteShortUrl(String fullShortUrl) {
		RLock lock = redissonClient.getLock(String.format(SHORT_LINK_DELETE_LOCK_KEY, fullShortUrl));
		lock.lock(10, TimeUnit.SECONDS);
		try {
			LambdaQueryWrapper<LinkDO> queryWrapper = Wrappers.lambdaQuery(LinkDO.class)
					.eq(LinkDO::getFullShortUrl, fullShortUrl)
					.eq(LinkDO::getUserId, UserContext.getUserId());
			LinkDO hasLinkDO = baseMapper.selectOne(queryWrapper);
			// 双重校验
			if (hasLinkDO == null) {
				throw new ServiceException(BaseErrorCode.NOT_EXIST_LINKS);
			}
			// 删除关联数据
			LambdaQueryWrapper<LinkAccessIpDO> deleteWrapper = Wrappers.lambdaQuery(LinkAccessIpDO.class)
					.eq(LinkAccessIpDO::getFullShortUrl, fullShortUrl);
			linkAccessIpMapper.delete(deleteWrapper);
			// 删除数据库记录
			baseMapper.deleteById(hasLinkDO.getId());
			// 删除缓存
			stringRedisTemplate.delete(String.format(GOTO_SHORT_LINK_KEY, fullShortUrl));
		} finally {
			if (lock.isHeldByCurrentThread()) {
				lock.unlock();
			}
		}
	}

	@Override
	public IPage<ShortLinkListRespDTO> listShortUrl(Integer pageNum, Integer pageSize) {
		Page<LinkDO> page = new Page<>(pageNum, pageSize);
		LambdaQueryWrapper<LinkDO> queryWrapper = Wrappers.lambdaQuery(LinkDO.class)
				.eq(LinkDO::getUserId, UserContext.getUserId());
		IPage<LinkDO> resultPage = baseMapper.selectPage(page, queryWrapper);
		return resultPage.convert(each -> BeanUtil.toBean(each, ShortLinkListRespDTO.class));
	}

	@Override
	public void redirect(String shortUri, HttpServletRequest request, HttpServletResponse response) throws IOException {
		// ================= 1. 构建完整短链 =================
		String fullShortUrl = buildFullShortUrl(request, shortUri);

		// ================= 2. 先查缓存 =================
		String originalUrl = getFromCache(fullShortUrl);
		if (originalUrl != null) {
			recordStatsAsync(fullShortUrl, request);
			response.sendRedirect(originalUrl);
			return;
		}

		// ================= 3. 布隆过滤器防穿透 =================
		if (!bloomFilter.contains(fullShortUrl)) {
			response.sendRedirect("/page/notfound");
			return;
		}

		// ================= 4. 空值缓存防击穿 =================
		if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(String.format(GOTO_IS_NULL_SHORT_LINK_KEY, fullShortUrl)))) {
			response.sendRedirect("/page/notfound");
			return;
		}

		// ================= 5. 加锁重建缓存 =================
		RLock lock = redissonClient.getLock(String.format(LOCK_GOTO_SHORT_LINK_KEY, fullShortUrl));
		lock.lock(5, TimeUnit.SECONDS);

		try {
			// 双检缓存
			String cached = getFromCache(fullShortUrl);
			if (cached != null) {
				recordStatsAsync(fullShortUrl, request);
				response.sendRedirect(cached);
				return;
			}

			// 再查空值缓存
			if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(String.format(GOTO_IS_NULL_SHORT_LINK_KEY,
					fullShortUrl)))) {
				response.sendRedirect("/page/notfound");
				return;
			}

			// ================= 6. 查数据库 =================
			LinkDO link = getValidShortLink(fullShortUrl);
			if (link == null) {
				stringRedisTemplate.opsForValue().set(
						String.format(GOTO_IS_NULL_SHORT_LINK_KEY, fullShortUrl),
						"-",
						30, TimeUnit.MINUTES
				);
				response.sendRedirect("/page/notfound");
				return;
			}

			// ================= 7. 回写缓存 =================
			cacheOriginUrl(fullShortUrl, link);

			// ================= 8. 统计（异步） =================
			recordStatsAsync(fullShortUrl, request);

			response.sendRedirect(link.getOriginUrl());

		} finally {
			if (lock.isHeldByCurrentThread()) {
				lock.unlock();
			}
		}
	}

	/**
	 * 生成短链
	 *
	 * @param requestParam 创建短链参数
	 */
	private String generateSuffix(ShortLinkCreateReqDTO requestParam) {
		int customGenerateCount = 0;
		String shorUri;
		while (true) {
			if (customGenerateCount > 10) {
				throw new ServiceException(BaseErrorCode.FREQUENT_GENERATE_LINKS);
			}
			String originUrl = requestParam.getOriginUrl();
			originUrl += UUID.randomUUID().toString();
			// 短链接哈希算法生成冲突问题如何解决？详情查看：https://nageoffer.com/shortlink/question
			shorUri = HashUtil.hashToBase62(originUrl);
			// 判断短链接是否存在为什么不使用Set结构？详情查看：https://nageoffer.com/shortlink/question
			// 如果布隆过滤器挂了，里边存的数据全丢失了，怎么恢复呢？详情查看：https://nageoffer.com/shortlink/question
			if (!bloomFilter.contains(createShortLinkDefaultDomain + "/" + shorUri)) {
				break;
			}
			customGenerateCount++;
		}
		return shorUri;
	}

	/**
	 * 构建完整短链
	 *
	 * @param request  请求
	 * @param shortUri 短链
	 */
	private String buildFullShortUrl(HttpServletRequest request, String shortUri) {
		String serverName = request.getServerName();
		int port = request.getServerPort();
		String portPart = (port == 80 || port == 443) ? "" : ":" + port;
		return serverName + portPart + "/" + shortUri;
	}

	/**
	 * 从缓存中获取原始链接
	 *
	 * @param fullShortUrl 完整短链接
	 */
	private String getFromCache(String fullShortUrl) {
		return stringRedisTemplate.opsForValue()
				.get(String.format(GOTO_SHORT_LINK_KEY, fullShortUrl));
	}

	/**
	 * 缓存原始链接
	 *
	 * @param fullShortUrl 完整短链接
	 * @param link         短链接实体
	 */
	private void cacheOriginUrl(String fullShortUrl, LinkDO link) {
		long ttl = LinkUtil.getLinkCacheValidTime(link.getValidDate());
		stringRedisTemplate.opsForValue().set(
				String.format(GOTO_SHORT_LINK_KEY, fullShortUrl),
				link.getOriginUrl(),
				ttl,
				TimeUnit.MILLISECONDS
		);
	}

	/**
	 * 获取有效的短链接
	 *
	 * @param fullShortUrl 完整短链接
	 */
	private LinkDO getValidShortLink(String fullShortUrl) {
		LambdaQueryWrapper<LinkDO> wrapper = Wrappers.lambdaQuery(LinkDO.class)
				.eq(LinkDO::getFullShortUrl, fullShortUrl)
				.eq(LinkDO::getDelFlag, 0)
				.eq(LinkDO::getEnableStatus, 0);

		LinkDO link = baseMapper.selectOne(wrapper);
		if (link == null) return null;

		if (link.getValidDate() != null && link.getValidDate().before(new Date())) {
			return null;
		}
		return link;
	}

	/**
	 * 短链接访问统计
	 *
	 * @param fullShortUrl 完整短链接
	 * @param request      HTTP 请求
	 */
	public void recordStatsAsync(String fullShortUrl, HttpServletRequest request) {
		// TODO 后续使用 MQ 消息队列异步消费
	}

}
