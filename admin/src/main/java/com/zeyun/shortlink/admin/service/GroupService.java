package com.zeyun.shortlink.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeyun.shortlink.admin.dao.entity.GroupDO;
import com.zeyun.shortlink.admin.dto.req.GroupSaveReqDTO;
import com.zeyun.shortlink.admin.dto.req.GroupSortReqDTO;
import com.zeyun.shortlink.admin.dto.req.GroupUpdateReqDTO;
import com.zeyun.shortlink.admin.dto.resp.GroupQueryRespDTO;

import java.util.List;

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

	void saveGroup(String username, GroupSaveReqDTO requestParam);

	/**
	 * 查询短链接分组列表
	 *
	 * @return 短链接分组列表
	 */
	List<GroupQueryRespDTO> listGroup();

	/**
	 * 更新短链接分组
	 *
	 * @param requestParam 更新短链接分组请求参数
	 */
	void updateGroup(GroupUpdateReqDTO requestParam);

	/**
	 * 删除短链接分组
	 *
	 * @param gid 分组gid
	 */
	void deleteGroup(String gid);

	/**
	 * 排序短链接分组
	 *
	 * @param requestParam 排序短链接分组请求参数
	 */
	void sortGroup(List<GroupSortReqDTO> requestParam);
}
