package com.zeyun.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.admin.service.LinkService;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dao.mapper.LinkMapper;
import org.springframework.stereotype.Service;

@Service
public class LinkServiceImpl
		extends ServiceImpl<LinkMapper, LinkDO>
		implements LinkService {

	/**
	 * 根据完整短链接获取可用的短链接信息
	 */
	public LinkDO getAvailableLink(String fullShortUrl) {
		return lambdaQuery()
				.eq(LinkDO::getFullShortUrl, fullShortUrl)
				.eq(LinkDO::getEnableStatus, 0)
				.eq(LinkDO::getDelFlag, 0)
				.one();
	}

	/**
	 * 点击次数 +1
	 */
	public void incrementClickNum(Long linkId) {
		lambdaUpdate()
				.eq(LinkDO::getId, linkId)
				.setSql("click_num = click_num + 1")
				.update();
	}
}
