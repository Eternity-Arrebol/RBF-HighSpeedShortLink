package com.zeyun.shortlink.project.dao.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@TableName("t_link_goto")
@Data
@Builder
@AllArgsConstructor
public class LinkGotoDO {

	/**
	 * id
	 */
	private Long id;
	/**
	 * 分组标识
	 */
	private String gid;
	/**
	 * 完整短链接
	 */
	private String fullShortUrl;
}
