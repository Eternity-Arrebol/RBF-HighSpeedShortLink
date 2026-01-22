package com.zeyun.model.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeyun.model.dao.BaseDO;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 短链接访问 IP 记录表 DO
 * 用于最简单的访问统计（不涉及登录）
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_link_access_ip")
@Builder
public class LinkAccessIpDO extends BaseDO {

	/**
	 * 主键 ID
	 */
	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 被访问的完整短链接
	 */
	private String fullShortUrl;

	/**
	 * 访问 IP 地址
	 */
	private String ip;
}
