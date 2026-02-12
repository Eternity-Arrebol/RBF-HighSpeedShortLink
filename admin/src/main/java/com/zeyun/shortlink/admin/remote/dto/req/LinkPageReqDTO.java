package com.zeyun.shortlink.admin.remote.dto.req;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

/**
 * 短链接分页请求参数
 */
@Data
public class LinkPageReqDTO extends Page {
	/**
	 * 请求标识
	 */
	private String gid;
}
