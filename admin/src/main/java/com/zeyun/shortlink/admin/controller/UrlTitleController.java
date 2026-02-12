package com.zeyun.shortlink.admin.controller;

import com.zeyun.shortlink.admin.common.convention.result.Result;
import com.zeyun.shortlink.admin.remote.LinkRemoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Url标题控制器
 */
@RestController
@RequiredArgsConstructor
public class UrlTitleController {
	/**
	 * 后续重构为spring cloud
	 */
	LinkRemoteService linkRemoteService = new LinkRemoteService(){};

	/**
	 * 根据url获取对应网站标题
	 */
	@GetMapping("/api/short-link/admin/v1/title")
	public Result<String> getUrlTitle(@RequestParam("url") String url) {
		return linkRemoteService.getUrlTitle(url);
	}
}
