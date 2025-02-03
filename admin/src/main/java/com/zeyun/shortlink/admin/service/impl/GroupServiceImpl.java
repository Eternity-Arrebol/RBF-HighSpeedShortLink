package com.zeyun.shortlink.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.shortlink.admin.dao.entity.GroupDO;
import com.zeyun.shortlink.admin.dao.mapper.GroupMapper;
import com.zeyun.shortlink.admin.dto.req.GroupSaveReqDTO;
import com.zeyun.shortlink.admin.dto.resp.GroupQueryRespDTO;
import com.zeyun.shortlink.admin.service.GroupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
				.build();
		baseMapper.insert(groupDO);
	}

	@Override
	public List<GroupQueryRespDTO> listGroup() {
		// TODO: 2025/2/3 从请求获取用户名
		String username = "admin";
		LambdaQueryWrapper<GroupDO> queryWrapper = new LambdaQueryWrapper<GroupDO>()
				.eq(GroupDO::getUsername, username)
				.orderByDesc(GroupDO::getSortOrder, GroupDO::getUpdateTime)
				.eq(GroupDO::getDelFlag, 0);
		List<GroupDO> groupDOS = baseMapper.selectList(queryWrapper);
		return BeanUtil.copyToList(groupDOS, GroupQueryRespDTO.class);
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
				// TODO: 2025/2/3 设置用户名
				.eq(GroupDO::getUsername, null);
		GroupDO hasGroup = baseMapper.selectOne(queryWrapper);
		return hasGroup != null;
	}
}
