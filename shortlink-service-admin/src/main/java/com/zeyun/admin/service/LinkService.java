package com.zeyun.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dto.req.ShortLinkCreateReqDTO;
import com.zeyun.model.dto.req.ShortLinkUpdateReqDTO;
import com.zeyun.model.dto.resp.ShortLinkCreateRespDTO;

public interface LinkService extends IService<LinkDO> {

	/**
	 * 创建短链接
	 */
	ShortLinkCreateRespDTO createShortUrl(ShortLinkCreateReqDTO requestParam);

	/**
	 * 更新短链接
	 */
	void updateShortUrl(ShortLinkUpdateReqDTO requestParam);

	/**
	 * 删除短链接
	 */
	void deleteShortUrl(String requestParam);
}