package com.zeyun.model.dto.resp;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatsDayTrendRespDTO {
	/**
	 * 日期（yyyy-MM-dd）
	 */
	private String day;

	/**
	 * PV
	 */
	private Long pv;

	/**
	 * UV
	 */
	private Long uv;
}
