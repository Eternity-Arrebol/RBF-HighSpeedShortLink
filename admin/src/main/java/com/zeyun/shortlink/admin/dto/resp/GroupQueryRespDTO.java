package com.zeyun.shortlink.admin.dto.resp;

import lombok.Data;

/**
 * 分组查询返回响应对象
 */
@Data
public class GroupQueryRespDTO {
	/**
	 * 分组标识
	 */
	private String gid;

	/**
	 * 分组名称
	 */
	private String name;

	/**
	 * 分组排序
	 */
	private Integer sortOrder;

	/**
	 * 分组下短链接数量
	 */
	private Integer linkCount;
}
