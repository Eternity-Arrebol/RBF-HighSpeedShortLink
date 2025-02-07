package com.zeyun.shortlink.project.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.shortlink.project.dao.entity.LinkDO;
import com.zeyun.shortlink.project.dao.mapper.LinkMapper;
import com.zeyun.shortlink.project.dto.req.LinkCreateReqDTO;
import com.zeyun.shortlink.project.dto.resp.LinkCreateRespDTO;
import com.zeyun.shortlink.project.service.LinkService;
import com.zeyun.shortlink.project.toolkit.HashUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 短链接接口实现层
 */
@Slf4j
@Service
public class LinkServiceImpl extends ServiceImpl<LinkMapper, LinkDO> implements LinkService {

	@Override
	public LinkCreateRespDTO createShortLink(LinkCreateReqDTO requestParam) {
		// 获取hash后的短链接
		String shortLinkSuffix = generateSuffix(requestParam);
		LinkDO linkDO = BeanUtil.toBean(requestParam, LinkDO.class);
		linkDO.setFullShortUrl(requestParam.getDomain() + "/" + shortLinkSuffix);
		linkDO.setShortUri(shortLinkSuffix);
		linkDO.setEnableStatus(1);
		baseMapper.insert(linkDO);
		return LinkCreateRespDTO.builder()
				.fullShortUrl(linkDO.getFullShortUrl())
				.originUrl(linkDO.getOriginUrl())
				.gid(linkDO.getGid())
				.build();
	}

	private String generateSuffix(LinkCreateReqDTO requestParam) {
		String originUrl = requestParam.getOriginUrl();
		return HashUtil.hashToBase62(originUrl);
	}
}
