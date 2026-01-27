package com.zeyun.model.dto.resp;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatsTopLinkRespDTO {
	/**
	 * 完整短链接
	 */
	private String fullShortUrl;

	/**
	 * 网站图标
	 */
	private String favicon;

	/**
	 * PV
	 */
	private Long pv;

	/**
	 * UV
	 */
	private Long uv;

	/**
	 * 描述
	 */
	private String description;
}
