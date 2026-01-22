package com.zeyun.model.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeyun.model.dao.BaseDO;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 短链接核心表 DO
 * 系统中最核心的业务实体
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_link")
@Builder
public class LinkDO extends BaseDO {

	/**
	 * 主键 ID
	 */
	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 创建该短链接的用户 ID
	 */
	private Long userId;

	/**
	 * 短链接域名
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
	 * 点击次数（最基础统计）
	 */
	private Integer clickNum;

	/**
	 * 启用状态：0-启用，1-禁用
	 */
	private Integer enableStatus;

	/**
	 * 有效期类型：0-永久，1-自定义
	 */
	private Integer validDateType;

	/**
	 * 失效时间
	 */
	private LocalDateTime validDate;

	/**
	 * 描述
	 */
	private String describe;
}
