package com.zeyun.shortlink.project.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeyun.shortlink.project.dao.entity.LinkDO;
import com.zeyun.shortlink.project.dto.req.LinkCreateReqDTO;
import com.zeyun.shortlink.project.dto.req.LinkPageReqDTO;
import com.zeyun.shortlink.project.dto.resp.LinkCreateRespDTO;

/**
 * 短链接接口层
 */
public interface LinkService extends IService<LinkDO> {
	/**
	 * 创建短链接
	 *
	 * @param requestParam 请求参数
	 * @return 短链接创建信息
	 */
	LinkCreateRespDTO createShortLink(LinkCreateReqDTO requestParam);

	/**
	 * 分页查询短链接
	 *
	 * @param requestParam 请求参数
	 * @return 分页数据
	 */
	IPage<LinkCreateRespDTO> pageShortLink(LinkPageReqDTO requestParam);
}
