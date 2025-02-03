package com.zeyun.shortlink.admin.dto.req;

import lombok.Data;

@Data
public class GroupSortReqDTO {

	/**
	 * 分组id
	 */
	private String gid;

	/**
	 * 排序
	 */
	private Integer sortOrder;
}
