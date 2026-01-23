package com.zeyun.admin.service.impl;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.text.StrBuilder;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.admin.service.LinkService;
import com.zeyun.common.biz.user.UserContext;
import com.zeyun.common.exception.ServiceException;
import com.zeyun.common.result.errorcode.BaseErrorCode;
import com.zeyun.common.util.HashUtil;
import com.zeyun.common.util.LinkUtil;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dao.mapper.LinkMapper;
import com.zeyun.model.dto.req.ShortLinkCreateReqDTO;
import com.zeyun.model.dto.resp.ShortLinkCreateRespDTO;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

import static com.zeyun.common.constant.RedisKeyConstant.GOTO_SHORT_LINK_KEY;

@Service
@RequiredArgsConstructor
public class LinkServiceImpl extends ServiceImpl<LinkMapper, LinkDO> implements LinkService {

	private final StringRedisTemplate stringRedisTemplate;
	private final RedissonClient redissonClient;
	private final RBloomFilter<String> bloomFilter;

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
				.domain(requestParam.getDomain())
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

	private String generateSuffix(ShortLinkCreateReqDTO requestParam) {
		// this.requestParam = requestParam;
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

}
