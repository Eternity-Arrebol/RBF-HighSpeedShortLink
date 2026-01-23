package com.zeyun.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dto.req.ShortLinkCreateReqDTO;
import com.zeyun.model.dto.resp.ShortLinkCreateRespDTO;

public interface LinkService extends IService<LinkDO> {

	/**
	 * 创建短链接
	 *
	 * @param requestParam 请求参数
	 */
	ShortLinkCreateRespDTO createShortUrl(ShortLinkCreateReqDTO requestParam);
}