package com.zeyun.admin.controller;

import com.zeyun.admin.service.LinkService;
import com.zeyun.common.result.R;
import com.zeyun.model.dto.req.ShortLinkCreateReqDTO;
import com.zeyun.model.dto.resp.ShortLinkCreateRespDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/url")
public class LinkController {

	private final LinkService linkService;

	/**
	 * 短链接跳转原始链接
	 */
	@PostMapping("/create")
	public R<ShortLinkCreateRespDTO> createShortUrl(@RequestBody ShortLinkCreateReqDTO requestParam) {
		return R.success(linkService.createShortUrl(requestParam));
	}
}
