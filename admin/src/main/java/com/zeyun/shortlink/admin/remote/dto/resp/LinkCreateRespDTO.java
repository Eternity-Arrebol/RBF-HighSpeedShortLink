package com.zeyun.shortlink.admin.remote.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * 短链接创建响应参数
 */
@Data
@Builder
@AllArgsConstructor
public class LinkCreateRespDTO {

	/**
	 * 分组信息
	 */
	private String gid;

	/**
	 * 原始链接
	 */
	private String originUrl;

	/**
	 * 短链接
	 */
	private String fullShortUrl;

}
