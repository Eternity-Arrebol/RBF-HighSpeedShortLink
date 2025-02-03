package com.zeyun.shortlink.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeyun.shortlink.admin.dao.entity.GroupDO;
import com.zeyun.shortlink.admin.dto.req.GroupSaveReqDTO;

/**
 * 短链接分组接口层
 */
public interface GroupService extends IService<GroupDO> {
	/**
	 * 新增短链接分组
	 *
	 * @param requestParam 新增短链接分组请求参数
	 */
	void saveGroup(GroupSaveReqDTO requestParam);
}
