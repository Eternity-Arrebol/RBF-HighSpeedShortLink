package com.zeyun.model.dto.resp;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ShortLinkCreateRespDTO {

	/**
	 * 完整短链接（系统内唯一业务标识）
	 */
	private String fullShortUrl;

	/**
	 * 原始长链接
	 */
	private String originUrl;

}
