package com.zeyun.shortlink.project.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeyun.shortlink.project.common.convention.result.Result;
import com.zeyun.shortlink.project.common.convention.result.Results;
import com.zeyun.shortlink.project.dto.req.LinkCreateReqDTO;
import com.zeyun.shortlink.project.dto.req.LinkPageReqDTO;
import com.zeyun.shortlink.project.dto.resp.LinkCreateRespDTO;
import com.zeyun.shortlink.project.service.LinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 短链接控制层
 */
@RestController
@RequiredArgsConstructor
public class LinkController {

	private final LinkService linkService;
	/**
	 * 创建短链接
	 */
	@PostMapping("/api/short-link/v1/create")
	public Result<LinkCreateRespDTO> createShortLink(@RequestBody LinkCreateReqDTO requestParam) {
		return Results.success(linkService.createShortLink(requestParam));
	}

	/**
	 * 分页查询短链接
	 */
	@GetMapping("/api/short-link/v1/page")
	public Result<IPage<LinkCreateRespDTO>> pageShortLink(LinkPageReqDTO requestParam) {
		return Results.success(linkService.pageShortLink(requestParam));
	}


}
