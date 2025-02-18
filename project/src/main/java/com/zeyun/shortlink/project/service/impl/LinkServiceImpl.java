package com.zeyun.shortlink.project.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.shortlink.project.common.constant.RedisKeyConstant;
import com.zeyun.shortlink.project.common.convention.exception.ServiceException;
import com.zeyun.shortlink.project.common.enums.ValiDateTypeEnum;
import com.zeyun.shortlink.project.dao.entity.LinkDO;
import com.zeyun.shortlink.project.dao.entity.LinkGotoDO;
import com.zeyun.shortlink.project.dao.mapper.LinkGotoMapper;
import com.zeyun.shortlink.project.dao.mapper.LinkMapper;
import com.zeyun.shortlink.project.dto.req.LinkCreateReqDTO;
import com.zeyun.shortlink.project.dto.req.LinkPageReqDTO;
import com.zeyun.shortlink.project.dto.req.LinkUpdateReqDTO;
import com.zeyun.shortlink.project.dto.resp.LinkCreateRespDTO;
import com.zeyun.shortlink.project.dto.resp.LinkGroupCountQueryRespDTO;
import com.zeyun.shortlink.project.dto.resp.LinkPageRespDTO;
import com.zeyun.shortlink.project.service.LinkService;
import com.zeyun.shortlink.project.toolkit.HashUtil;
import com.zeyun.shortlink.project.toolkit.LinkUtil;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 短链接接口实现层
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LinkServiceImpl extends ServiceImpl<LinkMapper, LinkDO> implements LinkService {

	private final RBloomFilter<String> shortUrlCreateCachePenetrationBloomFilter;
	private final LinkGotoMapper linkGotoMapper;
	private final StringRedisTemplate stringRedisTemplate;
	private final RedissonClient redissonClient;

	@Override
	@Transactional
	public LinkCreateRespDTO createShortLink(LinkCreateReqDTO requestParam) {
		// 获取hash后的短链接
		String shortLinkSuffix = generateSuffix(requestParam);
		String fullShortUrl = requestParam.getDomain() + "/" + shortLinkSuffix;

		LinkDO linkDO = BeanUtil.toBean(requestParam, LinkDO.class);
		linkDO.setFullShortUrl(fullShortUrl);
		linkDO.setShortUri(shortLinkSuffix);
		linkDO.setEnableStatus(1);
		LinkGotoDO linkGotoDO = LinkGotoDO.builder()
				.gid(requestParam.getGid())
				.fullShortUrl(fullShortUrl)
				.build();
		try {
			baseMapper.insert(linkDO);
			linkGotoMapper.insert(linkGotoDO);
		} catch (DuplicateKeyException e) {
			log.error("短链接重复:{}", fullShortUrl);
			throw new ServiceException("短链接重复");
		}
		// 缓存预热
		stringRedisTemplate.opsForValue().set(
				String.format(RedisKeyConstant.GOTO_SHORT_LINK_KEY, fullShortUrl),
				requestParam.getOriginUrl(),
				LinkUtil.getLinkCacheValidDate(requestParam.getValidDate()),
				TimeUnit.MILLISECONDS);
		shortUrlCreateCachePenetrationBloomFilter.add(fullShortUrl);
		return LinkCreateRespDTO.builder()
				.fullShortUrl("http://" + linkDO.getFullShortUrl())
				.originUrl(linkDO.getOriginUrl())
				.gid(linkDO.getGid())
				.build();
	}

	@Override
	public IPage<LinkPageRespDTO> pageShortLink(LinkPageReqDTO requestParam) {
		LambdaQueryWrapper<LinkDO> queryWrapper = new LambdaQueryWrapper<LinkDO>()
				.eq(LinkDO::getGid, requestParam.getGid())
				.eq(LinkDO::getDelFlag, 0)
				.eq(LinkDO::getEnableStatus, 1)
				.orderByDesc(LinkDO::getCreateTime);
		IPage<LinkDO> resultPage = baseMapper.selectPage(requestParam, queryWrapper);
		return resultPage.convert(item -> {
			LinkPageRespDTO linkPageRespDTO = BeanUtil.toBean(item, LinkPageRespDTO.class);
			linkPageRespDTO.setDomain("http://" + linkPageRespDTO.getDomain());
			return linkPageRespDTO;
		});
	}

	@Override
	public List<LinkGroupCountQueryRespDTO> listGroupLinkCount(List<String> requestParam) {
		QueryWrapper<LinkDO> queryWrapper = Wrappers.query();
		queryWrapper.eq("enable_status", 1)
				.in("gid", requestParam)
				.groupBy("gid")
				.select("gid as gid", "count(*) as count")
		;
		List<Map<String, Object>> linkDOList = baseMapper.selectMaps(queryWrapper);
		return BeanUtil.copyToList(linkDOList, LinkGroupCountQueryRespDTO.class);
	}

	@Override
	public void updateShortLink(LinkUpdateReqDTO requestParam) {
		LambdaQueryWrapper<LinkDO> queryWrapper = new LambdaQueryWrapper<LinkDO>()
				.eq(LinkDO::getGid, requestParam.getGid())
				.eq(LinkDO::getFullShortUrl, requestParam.getFullShortUrl())
				.eq(LinkDO::getDelFlag, 0)
				.eq(LinkDO::getEnableStatus, 1);
		LinkDO hasLinkDO = baseMapper.selectOne(queryWrapper);
		if (hasLinkDO != null) {
			if (Objects.equals(hasLinkDO.getGid(), requestParam.getGid())) {
				LambdaUpdateWrapper<LinkDO> updateWrapper = new LambdaUpdateWrapper<LinkDO>()
						.eq(LinkDO::getFullShortUrl, requestParam.getFullShortUrl())
						.eq(LinkDO::getGid, requestParam.getGid())
						.eq(LinkDO::getDelFlag, 0)
						.eq(LinkDO::getEnableStatus, 1)
						.set(Objects.equals(requestParam.getValidDateType(), ValiDateTypeEnum.PERMANENT.getType()),
								LinkDO::getValidDate, null);
				LinkDO linkDO = BeanUtil.toBean(requestParam, LinkDO.class);
				baseMapper.update(linkDO, updateWrapper);
			} else {
				// TODO: 2025/2/11 存在问题，在7. 功能扩展。- 第05节：短链接变更分组记录功能
			}
		}


	}

	@SneakyThrows
	@Override
	public void redirect(String shortUrl, ServletRequest request, ServletResponse response) {
		String serverName = request.getServerName();
		String fullShortUrl = serverName + "/" + shortUrl;
		String originalLink = stringRedisTemplate.opsForValue().get(String.format(
				RedisKeyConstant.GOTO_SHORT_LINK_KEY, fullShortUrl));
		if (StrUtil.isNotBlank(originalLink)) {
			((HttpServletResponse) response).sendRedirect(originalLink);
			return;
		}
		// 布隆过滤器判断
		if (!shortUrlCreateCachePenetrationBloomFilter.contains(fullShortUrl)) {
			((HttpServletResponse) response).sendRedirect("/page/notfound");
			return;
		}
		String gotoIsNullShortLink =
				stringRedisTemplate.opsForValue()
						.get(String.format(RedisKeyConstant.GOTO_IS_NULL_SHORT_LINK_KEY, fullShortUrl));
		if (StrUtil.isNotBlank(gotoIsNullShortLink)) {
			((HttpServletResponse) response).sendRedirect("/page/notfound");
			return;
		}

		RLock lock = redissonClient.getLock(String.format(RedisKeyConstant.LOCK_GOTO_SHORT_LINK_KEY,
				fullShortUrl));
		lock.lock();
		try {
			// 双重判断锁
			originalLink = stringRedisTemplate.opsForValue().get(String.format(
					RedisKeyConstant.GOTO_SHORT_LINK_KEY, fullShortUrl));
			if (StrUtil.isNotBlank(originalLink)) {
				((HttpServletResponse) response).sendRedirect(originalLink);
				return;
			}
			LambdaQueryWrapper<LinkGotoDO> linkGotoQueryWrapper = new LambdaQueryWrapper<LinkGotoDO>()
					.eq(LinkGotoDO::getFullShortUrl, fullShortUrl);
			LinkGotoDO linkGotoDO = linkGotoMapper.selectOne(linkGotoQueryWrapper);
			if (linkGotoDO == null) {
				// 严格来说需要进行封控
				stringRedisTemplate.opsForValue()
						.set(String.format(RedisKeyConstant.GOTO_IS_NULL_SHORT_LINK_KEY, fullShortUrl), "-", 30,
								TimeUnit.SECONDS);
				((HttpServletResponse) response).sendRedirect("/page/notfound");
				return;
			}
			LambdaQueryWrapper<LinkDO> queryWrapper = new LambdaQueryWrapper<LinkDO>()
					.eq(LinkDO::getGid, linkGotoDO.getGid())
					.eq(LinkDO::getFullShortUrl, fullShortUrl)
					.eq(LinkDO::getDelFlag, 0)
					.eq(LinkDO::getEnableStatus, 1);

			LinkDO linkDO = baseMapper.selectOne(queryWrapper);
			if (linkDO != null) {
				if(linkDO.getValidDate()!=null&&linkDO.getValidDate().before(new Date())){
					stringRedisTemplate.opsForValue()
							.set(String.format(RedisKeyConstant.GOTO_IS_NULL_SHORT_LINK_KEY, fullShortUrl), "-", 30,
									TimeUnit.SECONDS);
					((HttpServletResponse) response).sendRedirect("/page/notfound");
					return;
				}
				stringRedisTemplate.opsForValue().set(
						String.format(RedisKeyConstant.GOTO_SHORT_LINK_KEY, fullShortUrl),
						linkDO.getOriginUrl(),
						LinkUtil.getLinkCacheValidDate(linkDO.getValidDate()),
						TimeUnit.MILLISECONDS);
				((HttpServletResponse) response).sendRedirect(linkDO.getOriginUrl());
			}
		} finally {
			lock.unlock();
		}

	}

	private String generateSuffix(LinkCreateReqDTO requestParam) {
		String originUrl = requestParam.getOriginUrl();
		// 拼接时间戳
		originUrl += System.currentTimeMillis();
		String shortUrl;
		// 重试次数
		int numberOfRetries = 0;
		while (numberOfRetries < 10) {
			shortUrl = HashUtil.hashToBase62(originUrl);
			if (shortUrlCreateCachePenetrationBloomFilter.contains(requestParam.getDomain() + "/" + shortUrl)) {
				numberOfRetries++;
			} else return shortUrl;

		}
		throw new ServiceException("短链接创建错误，请重试");
	}
}
