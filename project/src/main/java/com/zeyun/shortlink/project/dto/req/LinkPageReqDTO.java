package com.zeyun.shortlink.project.dto.req;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeyun.shortlink.project.dao.entity.LinkDO;
import lombok.Data;

/**
 * 短链接分页请求参数
 */
@Data
public class LinkPageReqDTO extends Page<LinkDO> {
	/**
	 * 请求标识
	 */
	private String gid;
}
