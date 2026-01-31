package com.zeyun.model.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
public class DelayUpdateDbDTO implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	/**
	 * 主键 ID
	 */
	private Long id;

	/**
	 * 完整短链接（系统内唯一业务标识）
	 */
	private String fullShortUrl;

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
	private Date validDate;

	/**
	 * 版本号
	 */
	private Integer version;
}
