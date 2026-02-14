package com.zeyun.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.text.StrBuilder;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.admin.mq.producer.SaveStatisticsProducer;
import com.zeyun.admin.service.LinkService;
import com.zeyun.common.biz.user.UserContext;
import com.zeyun.common.exception.ServiceException;
import com.zeyun.common.result.errorcode.BaseErrorCode;
import com.zeyun.common.util.HashUtil;
import com.zeyun.common.util.LinkUtil;
import com.zeyun.model.dao.entity.LinkAccessDO;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dao.mapper.LinkAccessIpMapper;
import com.zeyun.model.dao.mapper.LinkMapper;
import com.zeyun.model.dto.req.ShortLinkCreateReqDTO;
import com.zeyun.model.dto.req.ShortLinkUpdateReqDTO;
import com.zeyun.model.dto.resp.ShortLinkCreateRespDTO;
import com.zeyun.model.dto.resp.ShortLinkListRespDTO;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Date;
import java.util.concurrent.ThreadPoolExecutor;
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
	private final SaveStatisticsProducer saveStatisticsProducer;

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
		// 如果失效时间小于当前时间，则抛出异常
		if (requestParam.getValidDate() != null && requestParam.getValidDate().before(new Date())) {
			throw new ServiceException(BaseErrorCode.TIME_OUT_OF_RANGE);
		}
		LinkDO linkDO = LinkDO.builder()
				.userId(UserContext.getUserId())
				.domain(LinkUtil.extractDomain(requestParam.getOriginUrl()))
				.shortUri(shortLinkSuffix)
				.fullShortUrl(fullShortUrl)
				.originUrl(originUrl)
				.validDateType(requestParam.getValidDateType())
				.validDate(requestParam.getValidDate())
				.favicon(getFavicon(originUrl))
				.description(requestParam.getDescription())
				.enableStatus(0)
				.version(0)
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
		// 如果失效时间小于当前时间，则抛出异常
		if (requestParam.getValidDate() != null && requestParam.getValidDate().before(new Date())) {
			throw new ServiceException(BaseErrorCode.TIME_OUT_OF_RANGE);
		}
		// 使用 LambdaUpdateWrapper 进行部分更新 (避免覆盖 clickNum 等统计字段)
		LambdaUpdateWrapper<LinkDO> updateWrapper = Wrappers.lambdaUpdate(LinkDO.class)
				.eq(LinkDO::getFullShortUrl, requestParam.getFullShortUrl())
				.eq(LinkDO::getUserId, UserContext.getUserId())
				.set(LinkDO::getOriginUrl, requestParam.getOriginUrl() != null ? requestParam.getOriginUrl() :
						hasLinkDO.getOriginUrl())
				.set(LinkDO::getDomain, LinkUtil.extractDomain(requestParam.getOriginUrl()))
				.set(LinkDO::getFavicon, getFavicon(requestParam.getOriginUrl()))
				.set(LinkDO::getDescription, requestParam.getDescription() != null ? requestParam.getDescription() :
						hasLinkDO.getDescription())
				.set(LinkDO::getVersion, 0);
		// 处理启用状态
		Integer newEnableStatus = requestParam.getEnableStatus() != null ? requestParam.getEnableStatus() :
				hasLinkDO.getEnableStatus();
		if (Integer.valueOf(2).equals(hasLinkDO.getEnableStatus()) && requestParam.getEnableStatus() == null) {
			newEnableStatus = 0;
		}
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
			throw new ServiceException(BaseErrorCode.MYSQL_UPDATE_ERROR);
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
			LambdaQueryWrapper<LinkAccessDO> deleteWrapper = Wrappers.lambdaQuery(LinkAccessDO.class)
					.eq(LinkAccessDO::getFullShortUrl, fullShortUrl);
			linkAccessIpMapper.delete(deleteWrapper);
			// 逻辑删除数据库记录
			baseMapper.delete(queryWrapper);
			// 删除缓存
			stringRedisTemplate.delete(String.format(GOTO_SHORT_LINK_KEY, fullShortUrl));
		} finally {
			if (lock.isHeldByCurrentThread()) {
				lock.unlock();
			}
		}
	}

	@Override
	public IPage<ShortLinkListRespDTO> listShortUrl(Integer pageNum, Integer pageSize, String orderDes,
													String orderAsc, String keyword) {
		Page<LinkDO> page = new Page<>(pageNum, pageSize);
		LambdaQueryWrapper<LinkDO> queryWrapper = Wrappers.lambdaQuery(LinkDO.class)
				.eq(LinkDO::getUserId, UserContext.getUserId());

		if (StrUtil.isNotBlank(keyword)) {
			queryWrapper.and(w -> w.like(LinkDO::getFullShortUrl, keyword)
					.or().like(LinkDO::getOriginUrl, keyword)
					.or().like(LinkDO::getDescription, keyword));
		}

		if (orderDes != null) {
			if ("click_num".equals(orderDes)) {
				queryWrapper.orderByDesc(LinkDO::getClickNum);
			} else if ("create_time".equals(orderDes)) {
				queryWrapper.orderByDesc(LinkDO::getCreateTime);
			}
		}
		if (orderAsc != null) {
			if ("click_num".equals(orderAsc)) {
				queryWrapper.orderByAsc(LinkDO::getClickNum);
			} else if ("create_time".equals(orderAsc)) {
				queryWrapper.orderByAsc(LinkDO::getCreateTime);
			}
		}
		IPage<LinkDO> resultPage = baseMapper.selectPage(page, queryWrapper);
		Date now = new Date();
		for (LinkDO each : resultPage.getRecords()) {
			Date validDate = each.getValidDate();
			if (validDate != null && validDate.before(now) && !Integer.valueOf(2).equals(each.getEnableStatus())) {
				each.setEnableStatus(2);
				baseMapper.update(null, Wrappers.lambdaUpdate(LinkDO.class)
						.eq(LinkDO::getId, each.getId())
						.eq(LinkDO::getUserId, UserContext.getUserId())
						.set(LinkDO::getEnableStatus, 2));
			}
		}
		return resultPage.convert(each -> BeanUtil.toBean(each, ShortLinkListRespDTO.class));
	}

	@Override
	public void redirect(String shortUri, HttpServletRequest request, HttpServletResponse response) throws IOException {
		// 构建完整短链
		/* String scheme = request.getScheme(); // http
		String serverName = request.getServerName(); // www.example.com
		int port = request.getServerPort();
		String portPart = (port == 80 || port == 443) ? "" : ":" + port;
		String old_fullShortUrl = scheme + "://" + serverName + portPart + "/" + shortUri;
		log.info("old_fullShortUrl: {}", old_fullShortUrl); // 注意nginx的配置 */

		// 更加方便的获取请求的完整URL
		String fullShortUrl = ServletUriComponentsBuilder.fromCurrentRequestUri().build().toUriString();
		// log.info("fullShortUrl: {}", fullShortUrl);

		// ==================== 2. L1缓存：热点数据快速返回 ====================
		String cachedUrl = getCachedOriginalUrl(fullShortUrl);
		if (cachedUrl != null) {
			doRedirect(response, cachedUrl, fullShortUrl, request);
			return;
		}

		if (!preCheckBefore(fullShortUrl, response)) {
			return;
		}

		// ==================== 5. 分布式锁：防止缓存击穿 ====================
		// 热点key失效时，只允许一个线程查DB并重建缓存
		RLock lock = redissonClient.getLock(String.format(LOCK_GOTO_SHORT_LINK_KEY, fullShortUrl));

		try {
			// 尝试获取锁，最多等待3秒，锁10秒后自动释放
			boolean acquired = lock.tryLock(3, 10, TimeUnit.SECONDS);

			if (!acquired) {
				// 未获取到锁，说明有其他线程在重建缓存
				// 短暂等待后重试读缓存（避免所有线程都去DB查询）
				log.debug("未获取到锁，等待其他线程重建缓存: {}", fullShortUrl);
				Thread.sleep(100);

				String retryCache = getCachedOriginalUrl(fullShortUrl);
				if (retryCache != null) {
					// 查到了跳转
					doRedirect(response, retryCache, fullShortUrl, request);
					return;
				}

				// 仍未命中，直接查DB（降级策略）
				log.warn("锁等待超时，降级直接查询DB: {}", fullShortUrl);
			}

			// ==================== 6. Double Check：避免重复查询 ====================
			cachedUrl = getCachedOriginalUrl(fullShortUrl);
			if (cachedUrl != null) {
				doRedirect(response, cachedUrl, fullShortUrl, request);
				return;
			}

			if (!preCheckBefore(fullShortUrl, response)) {
				return;
			}

			// ==================== 7. 查询数据库 ====================
			LambdaQueryWrapper<LinkDO> wrapper = Wrappers.lambdaQuery(LinkDO.class)
					.eq(LinkDO::getFullShortUrl, fullShortUrl)
					.eq(LinkDO::getDelFlag, 0);          // 未删除

			LinkDO link = baseMapper.selectOne(wrapper);

			// ==================== 8. 数据校验与缓存回写 ====================
			if (link == null) {
				try {
					stringRedisTemplate.opsForValue().set(
							String.format(GOTO_IS_NULL_SHORT_LINK_KEY, fullShortUrl),
							"-",
							5,
							TimeUnit.MINUTES
					);
				} catch (Exception e) {
					log.error("缓存空值失败: {}", fullShortUrl, e);
				}
				redirectToNotFound(response);
				return;
			}

			if (Integer.valueOf(1).equals(link.getEnableStatus()) || Integer.valueOf(2).equals(link.getEnableStatus())) {
				redirectToNotFound(response);
				return;
			}

			Date validDate = link.getValidDate();
			if (validDate != null && validDate.before(new Date())) {
				if (!Integer.valueOf(2).equals(link.getEnableStatus())) {
					baseMapper.update(null, Wrappers.lambdaUpdate(LinkDO.class)
							.eq(LinkDO::getId, link.getId())
							.set(LinkDO::getEnableStatus, 2));
					link.setEnableStatus(2);
				}
				try {
					stringRedisTemplate.delete(String.format(GOTO_SHORT_LINK_KEY, fullShortUrl));
				} catch (Exception e) {
					log.error("删除短链接缓存失败: {}", fullShortUrl, e);
				}
				redirectToNotFound(response);
				return;
			}

			// ==================== 9. 回写缓存（带随机过期时间） ====================
			String originalUrl = link.getOriginUrl();
			cacheLinkWithRandomTTL(fullShortUrl, originalUrl, link.getValidDate());

			// ==================== 10. 执行重定向与异步统计 ====================
			doRedirect(response, originalUrl, fullShortUrl, request);

		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			log.error("获取分布式锁被中断: {}", fullShortUrl, e);
			redirectToNotFound(response);
		} catch (Exception e) {
			log.error("短链接重定向异常: {}", fullShortUrl, e);
			redirectToNotFound(response);
		} finally {
			// ==================== 11. 释放锁 ====================
			try {
				if (lock != null && lock.isHeldByCurrentThread()) {
					lock.unlock();
				}
			} catch (Exception e) {
				log.error("释放锁异常", e);
			}
		}
	}

	private boolean preCheckBefore(String fullShortUrl, HttpServletResponse response) throws IOException {
		// 布隆过滤器：防止缓存穿透
		if (!bloomFilter.contains(fullShortUrl)) {
			log.warn("布隆过滤器拦截不存在的短链: {}", fullShortUrl);
			redirectToNotFound(response);
			return false;
		}
		// 空值缓存：防止恶意攻击
		if (isNullCacheExists(fullShortUrl)) {
			log.debug("命中空值缓存: {}", fullShortUrl);
			redirectToNotFound(response);
			return false;
		}
		return true;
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
	 * 从缓存获取原始URL
	 */
	private String getCachedOriginalUrl(String fullShortUrl) {
		try {
			return stringRedisTemplate.opsForValue()
					.get(String.format(GOTO_SHORT_LINK_KEY, fullShortUrl));
		} catch (Exception e) {
			log.error("Redis查询异常: {}", fullShortUrl, e);
			return null;
		}
	}

	/**
	 * 检查空值缓存是否存在
	 */
	private boolean isNullCacheExists(String fullShortUrl) {
		try {
			return Boolean.TRUE.equals(stringRedisTemplate.hasKey(
					String.format(GOTO_IS_NULL_SHORT_LINK_KEY, fullShortUrl)));
		} catch (Exception e) {
			log.error("检查空值缓存异常: {}", fullShortUrl, e);
			return false;
		}
	}

	/**
	 * 缓存短链（带随机TTL，防止缓存雪崩）
	 */
	private void cacheLinkWithRandomTTL(String fullShortUrl, String originalUrl, Date validDate) {
		try {
			// 计算基础过期时间
			long baseTTL = LinkUtil.getLinkCacheValidTime(validDate);

			// 添加随机时间（±10%），防止大量缓存同时失效
			long randomOffset = (long) (baseTTL * 0.1 * Math.random());
			long finalTTL = baseTTL + randomOffset;

			stringRedisTemplate.opsForValue().set(
					String.format(GOTO_SHORT_LINK_KEY, fullShortUrl),
					originalUrl,
					finalTTL,
					TimeUnit.MILLISECONDS
			);

			log.debug("缓存短链成功: {}, TTL: {}ms", fullShortUrl, finalTTL);
		} catch (Exception e) {
			log.error("缓存短链失败: {}", fullShortUrl, e);
		}
	}

	/**
	 * 执行重定向并异步记录统计
	 */
	private void doRedirect(HttpServletResponse response, String originalUrl,
							String fullShortUrl, HttpServletRequest request) throws IOException {
		recordStatsAsyncWithMQ(fullShortUrl, request);
		// recordStatsAsync(fullShortUrl, request);
		// 执行302重定向
		response.sendRedirect(originalUrl);
	}

	/**
	 * 重定向到404页面
	 */
	private void redirectToNotFound(HttpServletResponse response) throws IOException {
		response.sendRedirect("/404");
	}

	// @SneakyThrows
	private String getFavicon(String url) {
		try {
			URL targetUrl = new URL(url);
			HttpURLConnection connection = (HttpURLConnection) targetUrl.openConnection();
			connection.setRequestMethod("GET");
			connection.connect();
			int responseCode = connection.getResponseCode();
			if (HttpURLConnection.HTTP_OK == responseCode) {
				Document document = Jsoup.connect(url).get();
				Element faviconLink = document.select("link[rel~=(?i)^(shortcut )?icon]").first();
				if (faviconLink != null) {
					return faviconLink.attr("abs:href");
				}
			}
		} catch (IOException e) {
			log.error("获取网站图标异常: {}", url);
		}
		return null;
	}

	/**
	 * 异步记录访问统计
	 * <p>
	 * 设计思路：
	 * 1. 使用独立线程池，避免阻塞重定向主流程
	 * 2. 异常捕获，确保统计失败不影响重定向
	 * 3. 后续可升级为MQ实现，解耦统计逻辑
	 */
	@Resource
	private ThreadPoolExecutor statsExecutor;

	private void recordStatsAsync(String fullShortUrl, HttpServletRequest request) {
		String ip = null;
		String os = null;
		String browser = null;
		String device = null;
		String network = null;
		try {
			ip = LinkUtil.getActualIp(request);
			if (ip != null && ip.contains(",")) {
				ip = ip.split(",")[0].trim();
			}
			os = LinkUtil.getOs(request);
			browser = LinkUtil.getBrowser(request);
			device = LinkUtil.getDevice(request);
			network = LinkUtil.getNetwork(request);
		} catch (Exception e) {
			log.error("提取访问统计信息失败，短链接: {}", fullShortUrl, e);
		}
		String finalIp = ip;
		String finalOs = os;
		String finalBrowser = browser;
		String finalDevice = device;
		String finalNetwork = network;
		statsExecutor.execute(() -> {
			try {
				LinkAccessDO linkAccessDO = LinkAccessDO.builder()
						.fullShortUrl(fullShortUrl)
						.ip(finalIp)
						.os(finalOs)
						.browser(finalBrowser)
						.device(finalDevice)
						.network(finalNetwork)
						.build();
				linkAccessIpMapper.insert(linkAccessDO);
			} catch (Exception e) {
				log.error("异步写入访问记录失败，短链接: {}", fullShortUrl, e);
			}
			// 点击量统计
			// TODO: 2026/1/25 redis自增，然后一起写入数据库
			// 直接写入数据库中
			UpdateWrapper<LinkDO> updateWrapper = new UpdateWrapper<LinkDO>()
					.eq("full_short_url", fullShortUrl)
					.setSql("click_num = click_num + 1");
			try {
				baseMapper.update(null, updateWrapper);
			} catch (Exception e) {
				log.error("异步更新点击量失败，短链接: {}", fullShortUrl, e);
			}

		});
	}

	/**
	 * 异步记录访问统计（rocketmq）
	 * 无需等待响应，无需顺序消费
	 */
	private void recordStatsAsyncWithMQ(String fullShortUrl, HttpServletRequest request) {
		String ip = LinkUtil.getActualIp(request);
		if (ip != null && ip.contains(",")) {
			ip = ip.split(",")[0].trim();
		}
		String os = LinkUtil.getOs(request);
		String browser = LinkUtil.getBrowser(request);
		String device = LinkUtil.getDevice(request);
		String network = LinkUtil.getNetwork(request);
		String finalIp = ip;

		statsExecutor.execute(() -> {
			try {
				LinkAccessDO linkAccessDO = LinkAccessDO.builder()
						.fullShortUrl(fullShortUrl)
						.ip(finalIp)
						.os(os)
						.browser(browser)
						.device(device)
						.network(network)
						.build();
				saveStatisticsProducer.sendRedirectStatisticAsync(linkAccessDO);
			} catch (Exception e) {
				log.error("异步发送统计消息失败，短链接: {}", fullShortUrl, e);
			}
		});
	}

}
