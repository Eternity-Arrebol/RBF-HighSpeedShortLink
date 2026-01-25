package com.zeyun.model.dto.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShortLinkUpdateReqDTO {
	/**
	 * 完整短链接（系统内唯一业务标识）
	 */
	private String fullShortUrl;

	/**
	 * 原始长链接
	 */
	private String originUrl;

	/**
	 * 启用状态：0-启用，1-禁用，2-已过期
	 */
	private Integer enableStatus;

	/**
	 * 有效期类型：0-永久，1-自定义
	 */
	private Integer validDateType;

	/**
	 * 失效时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date validDate;

	/**
	 * 描述
	 */
	private String description;
}
