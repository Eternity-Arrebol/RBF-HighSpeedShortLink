package com.zeyun.model.dto.resp;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatsNameValueRespDTO {
	/**
	 * 名称
	 */
	private String name;

	/**
	 * 数值
	 */
	private Long value;
}
