package com.zeyun.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeyun.model.dao.entity.LinkDO;
import com.zeyun.model.dto.req.ShortLinkCreateReqDTO;
import com.zeyun.model.dto.req.ShortLinkUpdateReqDTO;
import com.zeyun.model.dto.resp.ShortLinkCreateRespDTO;
import com.zeyun.model.dto.resp.ShortLinkListRespDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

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

	/**
	 * 分页查询短链接
	 *
	 * @param pageNum  当前页
	 * @param pageSize 页大小
	 * @param orderDes 降序字段
	 * @param orderAsc 升序字段
	 * @param keyword  搜索关键字
	 * @return 短链接分页返回
	 */
	IPage<ShortLinkListRespDTO> listShortUrl(Integer pageNum, Integer pageSize, String orderDes, String orderAsc, String keyword);

	/**
	 * 重定向短链接
	 */
	void redirect(String shortUri, HttpServletRequest request, HttpServletResponse response) throws IOException;
}