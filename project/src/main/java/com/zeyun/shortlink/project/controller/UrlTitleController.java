package com.zeyun.shortlink.project.controller;

import com.zeyun.shortlink.project.common.convention.result.Result;
import com.zeyun.shortlink.project.common.convention.result.Results;
import com.zeyun.shortlink.project.service.UrlTitleService;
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
	private final UrlTitleService urlTitleService;

	/**
	 * 根据url获取对应网站标题
	 */
	@GetMapping("/api/short-link/v1/title")
	public Result<String> getUrlTitle(@RequestParam("url") String url) {

		return Results.success(urlTitleService.getTitleByUrl(url));
	}
}
