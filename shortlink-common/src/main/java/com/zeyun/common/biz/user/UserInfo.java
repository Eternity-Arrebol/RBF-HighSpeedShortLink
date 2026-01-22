package com.zeyun.common.biz.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInfo {

	/**
	 * 用户 ID
	 */
	// @JSONField(name = "id")
	private Long userId;

	/**
	 * 用户名
	 */
	private String username;

}