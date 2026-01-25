package com.zeyun.model.dto.resp;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatsHourCountRespDTO {
	/**
	 * 小时（0-23）
	 */
	private Integer hour;

	/**
	 * PV
	 */
	private Long pv;
}
