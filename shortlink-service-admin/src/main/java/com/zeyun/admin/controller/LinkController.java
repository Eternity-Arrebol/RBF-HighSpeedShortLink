package com.zeyun.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeyun.admin.service.LinkService;
import com.zeyun.common.result.R;
import com.zeyun.common.result.errorcode.BaseErrorCode;
import com.zeyun.model.dto.req.ShortLinkCreateReqDTO;
import com.zeyun.model.dto.req.ShortLinkUpdateReqDTO;
import com.zeyun.model.dto.resp.ShortLinkCreateRespDTO;
import com.zeyun.model.dto.resp.ShortLinkListRespDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
public class LinkController {

	private final LinkService linkService;

	/**
	 * 短链接跳转原始链接
	 */
	@GetMapping("/{short-uri}")
	public void redirect(@PathVariable("short-uri") String shortUri, HttpServletRequest request,
						 HttpServletResponse response) throws IOException {
		linkService.redirect(shortUri, request, response);
	}

	/**
	 * 创建短链接
	 */
	@PostMapping("/api/short-link/v1/url/create")
	public R<ShortLinkCreateRespDTO> createShortUrl(@RequestBody ShortLinkCreateReqDTO requestParam) {
		return R.success(linkService.createShortUrl(requestParam));
	}

	/**
	 * 修改短链接信息
	 */
	@PostMapping("/api/short-link/v1/url/update")
	public R<Void> updateShortUrl(@RequestBody ShortLinkUpdateReqDTO requestParam) {
		linkService.updateShortUrl(requestParam);
		return R.success(BaseErrorCode.SUCCESS_UPDATE);
	}

	/**
	 * 删除短链接
	 *
	 * @param requestParam 完整短链接
	 */
	@GetMapping("/api/short-link/v1/url/delete")
	public R<Void> deleteShortUrl(@RequestParam("fullShortUrl") String requestParam) {
		linkService.deleteShortUrl(requestParam);
		return R.success(BaseErrorCode.SUCCESS_DELETE);
	}

	/**
	 * 分页查询短链接
	 */
	@GetMapping("/api/short-link/v1/url/list")
	public R<IPage<ShortLinkListRespDTO>> listShortUrl(@RequestParam("pageNum") Integer pageNum,
													   @RequestParam("pageSize") Integer pageSize,
													   @RequestParam(value = "orderDes", required = false) String orderDes,
													   @RequestParam(value = "orderAsc", required = false) String orderAsc,
													   @RequestParam(value = "keyword", required = false) String keyword) {
		return R.success(linkService.listShortUrl(pageNum, pageSize, orderDes, orderAsc, keyword));
	}
}
