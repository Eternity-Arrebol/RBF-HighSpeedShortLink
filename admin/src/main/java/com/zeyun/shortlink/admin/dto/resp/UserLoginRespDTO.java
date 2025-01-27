package com.zeyun.shortlink.admin.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;


/**
 * 用户登录返回响应
 */

@Data
@AllArgsConstructor
public class UserLoginRespDTO {

	/**
	 * token
	 */
	private String token;

}
