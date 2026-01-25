package com.zeyun.model.dto.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class ShortLinkListRespDTO {
	/**
	 * 主键 ID
	 */
	private Long id;

	/**
	 * 短链接域名 指定哪个域名生成短链接
	 */
	private String domain;

	/**
	 * 短码（path 部分）
	 */
	private String shortUri;

	/**
	 * 完整短链接（系统内唯一业务标识）
	 */
	private String fullShortUrl;

	/**
	 * 原始长链接
	 */
	private String originUrl;

	/**
	 * 网站标识
	 */
	private String favicon;

	/**
	 * 点击次数（最基础统计）
	 */
	private Integer clickNum;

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

	/**
	 * 创建时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	/**
	 * 更新时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;
}
