package com.zeyun.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeyun.admin.service.LinkService;
import com.zeyun.common.result.R;
import com.zeyun.common.result.errorcode.BaseErrorCode;
import com.zeyun.model.dto.req.ShortLinkCreateReqDTO;
import com.zeyun.model.dto.req.ShortLinkUpdateReqDTO;
import com.zeyun.model.dto.resp.ShortLinkCreateRespDTO;
import com.zeyun.model.dto.resp.ShortLinkListRespDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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

	/**
	 * 修改短链接信息
	 */
	@PostMapping("/update")
	public R<Void> updateShortUrl(@RequestBody ShortLinkUpdateReqDTO requestParam) {
		linkService.updateShortUrl(requestParam);
		return R.success(BaseErrorCode.SUCCESS_UPDATE);
	}

	/**
	 * 删除短链接
	 * @param requestParam 完整短链接
	 */
	@GetMapping("/delete")
	public R<Void> deleteShortUrl(@RequestParam("fullShortUrl") String requestParam) {
		linkService.deleteShortUrl(requestParam);
		return R.success(BaseErrorCode.SUCCESS_DELETE);
	}

	/**
	 * 分页查询短链接
	 */
	@GetMapping("/list")
	public R<IPage<ShortLinkListRespDTO>> listShortUrl(@RequestParam("pageNum") Integer pageNum, @RequestParam("pageSize") Integer pageSize) {
		return R.success(linkService.listShortUrl(pageNum, pageSize));
	}
}
