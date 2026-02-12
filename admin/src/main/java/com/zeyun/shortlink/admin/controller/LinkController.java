package com.zeyun.shortlink.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeyun.shortlink.admin.common.convention.result.Result;
import com.zeyun.shortlink.admin.common.convention.result.Results;
import com.zeyun.shortlink.admin.remote.LinkRemoteService;
import com.zeyun.shortlink.admin.remote.dto.req.LinkCreateReqDTO;
import com.zeyun.shortlink.admin.remote.dto.req.LinkPageReqDTO;
import com.zeyun.shortlink.admin.remote.dto.req.LinkUpdateReqDTO;
import com.zeyun.shortlink.admin.remote.dto.resp.LinkCreateRespDTO;
import com.zeyun.shortlink.admin.remote.dto.resp.LinkPageRespDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 短链接后管控制层
 */
@RestController
public class LinkController {
	/**
	 * 后续重构为spring cloud
	 */
	LinkRemoteService linkRemoteService = new LinkRemoteService(){};

	/**
	 * 创建短链接
	 */
	@PostMapping("/api/short-link/admin/v1/create")
	public Result<LinkCreateRespDTO> createShortLink(@RequestBody LinkCreateReqDTO requestParam) {
		return linkRemoteService.createShortLink(requestParam);
	}

	/**
	 * 修改短链接
	 */
	@PostMapping("/api/short-link/admin/v1/update")
	public Result<Void> updateShortLink(@RequestBody LinkUpdateReqDTO requestParam) {
		// linkRemoteService.updateShortLink(requestParam);
		return Results.success();
	}
	/**
	 * 分页查询短链接
	 */
	@GetMapping("/api/short-link/admin/v1/page")
	public Result<IPage<LinkPageRespDTO>> pageShortLink(@RequestBody LinkPageReqDTO requestParam) {
		return linkRemoteService.pageShortLink(requestParam);
	}

}
