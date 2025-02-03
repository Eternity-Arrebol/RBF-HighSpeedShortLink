package com.zeyun.shortlink.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.shortlink.admin.common.biz.user.UserContext;
import com.zeyun.shortlink.admin.dao.entity.GroupDO;
import com.zeyun.shortlink.admin.dao.mapper.GroupMapper;
import com.zeyun.shortlink.admin.dto.req.GroupSaveReqDTO;
import com.zeyun.shortlink.admin.dto.req.GroupSortReqDTO;
import com.zeyun.shortlink.admin.dto.req.GroupUpdateReqDTO;
import com.zeyun.shortlink.admin.dto.resp.GroupQueryRespDTO;
import com.zeyun.shortlink.admin.service.GroupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 短链接分组接口实现层
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GroupServiceImpl extends ServiceImpl<GroupMapper, GroupDO> implements GroupService {

	@Override
	public void saveGroup(GroupSaveReqDTO requestParam) {
		String gid;
		do {
			gid = RandomUtil.randomString(6);
			// 不存在就跳出
		} while (availableGid(gid));

		// 生成6位随机数
		GroupDO groupDO = GroupDO.builder()
				.gid(gid)
				.sortOrder(0) // 分组排序，默认0
				.name(requestParam.getName())
				.username(UserContext.getUsername())
				.build();
		baseMapper.insert(groupDO);
	}

	@Override
	public List<GroupQueryRespDTO> listGroup() {
		LambdaQueryWrapper<GroupDO> queryWrapper = new LambdaQueryWrapper<GroupDO>()
				.eq(GroupDO::getUsername, UserContext.getUsername())
				.orderByDesc(GroupDO::getSortOrder, GroupDO::getUpdateTime)
				.eq(GroupDO::getDelFlag, 0);
		List<GroupDO> groupDOS = baseMapper.selectList(queryWrapper);
		return BeanUtil.copyToList(groupDOS, GroupQueryRespDTO.class);
	}

	@Override
	public void updateGroup(GroupUpdateReqDTO requestParam) {
		LambdaUpdateWrapper<GroupDO> updateWrapper = new LambdaUpdateWrapper<GroupDO>()
				.eq(GroupDO::getUsername, UserContext.getUsername())
				.eq(GroupDO::getGid, requestParam.getGid())
				.eq(GroupDO::getDelFlag, 0);
		GroupDO groupDO = new GroupDO();
		groupDO.setName(requestParam.getName());
		baseMapper.update(groupDO, updateWrapper);
	}

	@Override
	public void deleteGroup(String gid) {
		LambdaUpdateWrapper<GroupDO> updateWrapper = new LambdaUpdateWrapper<GroupDO>()
				.eq(GroupDO::getGid, gid)
				.eq(GroupDO::getDelFlag, 0);
		GroupDO groupDO = new GroupDO();
		groupDO.setDelFlag(1);
		baseMapper.update(groupDO, updateWrapper);
	}

	@Transactional
	@Override
	public void sortGroup(List<GroupSortReqDTO> requestParam) {
		for (GroupSortReqDTO groupSortReqDTO : requestParam) {
			LambdaUpdateWrapper<GroupDO> updateWrapper = new LambdaUpdateWrapper<GroupDO>()
					.eq(GroupDO::getUsername, UserContext.getUsername())
					.eq(GroupDO::getGid, groupSortReqDTO.getGid())
					.eq(GroupDO::getDelFlag, 0);
			GroupDO groupDO = GroupDO.builder()
					.sortOrder(groupSortReqDTO.getSortOrder())
					.build();
			baseMapper.update(groupDO, updateWrapper);
		}

	}

	/**
	 * 验证gid是否存在
	 *
	 * @param gid gid
	 * @return true:存在 false:不存在
	 */
	private boolean availableGid(String gid) {
		LambdaQueryWrapper<GroupDO> queryWrapper = new LambdaQueryWrapper<GroupDO>()
				.eq(GroupDO::getGid, gid)
				.eq(GroupDO::getUsername, UserContext.getUsername());
		GroupDO hasGroup = baseMapper.selectOne(queryWrapper);
		return hasGroup != null;
	}
}
