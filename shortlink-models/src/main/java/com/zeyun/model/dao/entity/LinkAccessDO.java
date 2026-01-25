package com.zeyun.model.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeyun.model.dao.BaseDO;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * 短链接访问 IP 记录表 DO
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_link_access")
@Builder
public class LinkAccessDO extends BaseDO implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;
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

	/**
	 * 访问操作系统
	 */
	private String os;

	/**
	 * 访问浏览器
	 */
	private String browser;

	/**
	 * 访问设备
	 */
	private String device;

	/**
	 * 访问网络
	 */
	private String network;
}
