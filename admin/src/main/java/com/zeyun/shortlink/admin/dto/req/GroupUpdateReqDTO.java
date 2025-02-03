package com.zeyun.shortlink.admin.dto.req;

import lombok.Data;


/**
 * 分组更新请求参数
 */
@Data
public class GroupUpdateReqDTO {

	/**
	 * 分组标识
	 */
	private String gid;

	/**
	 * 分组名
	 */
	private String name;
}
