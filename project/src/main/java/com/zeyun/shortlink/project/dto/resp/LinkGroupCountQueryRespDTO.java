package com.zeyun.shortlink.project.dto.resp;

import lombok.Data;

/**
 * 短链接分组查询数量返回对象
 */
@Data
public class LinkGroupCountQueryRespDTO {
	/**
	 * 分组id
	 */
	private String gid;

	/**
	 * 分组数量
	 */
	private Integer count;
}
