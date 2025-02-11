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
import com.zeyun.shortlink.admin.dto.resp.LinkGroupCountQueryRespDTO;
import com.zeyun.shortlink.admin.remote.LinkRemoteService;
import com.zeyun.shortlink.admin.service.GroupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 短链接分组接口实现层
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GroupServiceImpl extends ServiceImpl<GroupMapper, GroupDO> implements GroupService {

	/**
	 * 后续重构为spring cloud
	 */
	LinkRemoteService linkRemoteService = new LinkRemoteService() {
	};

	@Override
	public void saveGroup(GroupSaveReqDTO requestParam) {
		saveGroup(UserContext.getUsername(), requestParam);
	}

	@Override
	public void saveGroup(String username, GroupSaveReqDTO requestParam) {
		String gid;
		do {
			gid = RandomUtil.randomString(6);
			// 不存在就跳出
		} while (availableGid(username, gid));

		// 生成6位随机数
		GroupDO groupDO = GroupDO.builder()
				.gid(gid)
				.sortOrder(0) // 分组排序，默认0
				.name(requestParam.getName())
				.username(username)
				.build();
		baseMapper.insert(groupDO);
	}

	@Override
	public List<GroupQueryRespDTO> listGroup() {
		System.out.println("------" + UserContext.getUsername());
		LambdaQueryWrapper<GroupDO> queryWrapper = new LambdaQueryWrapper<GroupDO>()
				.eq(GroupDO::getUsername, UserContext.getUsername())
				.eq(GroupDO::getDelFlag, 0)
				.orderByDesc(GroupDO::getSortOrder, GroupDO::getUpdateTime);
		List<GroupDO> groups = baseMapper.selectList(queryWrapper);
		// 查询分组下的数量
		List<LinkGroupCountQueryRespDTO> listGroupCount =
				linkRemoteService.listGroupLinkCount(groups.stream().map(GroupDO::getGid).toList()).getData();

		Map<String, Integer> groupCountMap = listGroupCount.stream()
				.collect(Collectors.toMap(LinkGroupCountQueryRespDTO::getGid, LinkGroupCountQueryRespDTO::getCount));

		// 转换并设置linkCount
		List<GroupQueryRespDTO> groupQueryRespDTOList = groups.stream()
				.map(group -> {
					GroupQueryRespDTO respDTO = BeanUtil.copyProperties(group, GroupQueryRespDTO.class);
					respDTO.setLinkCount(groupCountMap.getOrDefault(group.getGid(), 0));
					return respDTO;
				})
				.collect(Collectors.toList());
		return groupQueryRespDTOList;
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
	 * @param username 用户名
	 * @param gid      分组id
	 * @return true存在，false不存在
	 */
	private boolean availableGid(String username, String gid) {
		LambdaQueryWrapper<GroupDO> queryWrapper = new LambdaQueryWrapper<GroupDO>()
				.eq(GroupDO::getGid, gid)
				.eq(GroupDO::getUsername, username);
		GroupDO hasGroup = baseMapper.selectOne(queryWrapper);
		return hasGroup != null;
	}
}
