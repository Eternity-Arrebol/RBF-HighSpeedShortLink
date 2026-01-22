package com.zeyun.model.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeyun.model.dao.BaseDO;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户表 DO
 * 用于标识系统中的用户，仅承担“归属关系”职责
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_user")
@Builder
public class UserDO extends BaseDO {

	/**
	 * 用户主键 ID
	 */
	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 用户名（唯一）
	 */
	private String username;

	/**
	 * 用户昵称（展示用）
	 */
	private String nickName;

	/**
	 * 用户密码（当前阶段可不使用，预留）
	 */
	private String password;

	/**
	 * 用户状态：0-正常，1-禁用
	 */
	private Integer status;
}
