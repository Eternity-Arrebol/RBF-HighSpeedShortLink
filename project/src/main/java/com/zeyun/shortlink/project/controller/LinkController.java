package com.zeyun.shortlink.project.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeyun.shortlink.project.common.convention.result.Result;
import com.zeyun.shortlink.project.common.convention.result.Results;
import com.zeyun.shortlink.project.dto.req.LinkCreateReqDTO;
import com.zeyun.shortlink.project.dto.req.LinkPageReqDTO;
import com.zeyun.shortlink.project.dto.req.LinkUpdateReqDTO;
import com.zeyun.shortlink.project.dto.resp.LinkCreateRespDTO;
import com.zeyun.shortlink.project.dto.resp.LinkGroupCountQueryRespDTO;
import com.zeyun.shortlink.project.dto.resp.LinkPageRespDTO;
import com.zeyun.shortlink.project.service.LinkService;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 短链接控制层
 */
@RestController
@RequiredArgsConstructor
public class LinkController {

	private final LinkService linkService;

	/**
	 * 短链接跳转原始链接
	 */
	@GetMapping("/{short-url}")
	public void redirect(@PathVariable("short-url") String shortUrl, ServletRequest request,
						 ServletResponse response) {
		linkService.redirect(shortUrl, request, response);
	}

	/**
	 * 创建短链接
	 */
	@PostMapping("/api/short-link/v1/create")
	public Result<LinkCreateRespDTO> createShortLink(@RequestBody LinkCreateReqDTO requestParam) {
		return Results.success(linkService.createShortLink(requestParam));
	}

	/**
	 * 修改短链接
	 */
	@PutMapping("/api/short-link/v1/update")
	public Result<Void> updateShortLink(@RequestBody LinkUpdateReqDTO requestParam) {
		linkService.updateShortLink(requestParam);
		return Results.success();
	}

	/**
	 * 分页查询短链接
	 */
	@GetMapping("/api/short-link/v1/page")
	public Result<IPage<LinkPageRespDTO>> pageShortLink(LinkPageReqDTO requestParam) {
		return Results.success(linkService.pageShortLink(requestParam));
	}

	/**
	 * 分组查询短链接数量
	 */
	@GetMapping("/api/short-link/v1/count")
	public Result<List<LinkGroupCountQueryRespDTO>> listGroupLinkCount(@RequestParam("requestParam") List<String> requestParam) {
		return Results.success(linkService.listGroupLinkCount(requestParam));
	}

}
