package com.zeyun.shortlink.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.shortlink.admin.common.convention.exception.ClientException;
import com.zeyun.shortlink.admin.common.enums.UserErrorCodeEnum;
import com.zeyun.shortlink.admin.dao.entity.UserDO;
import com.zeyun.shortlink.admin.dao.mapper.UserMapper;
import com.zeyun.shortlink.admin.dto.resp.UserRespDTO;
import com.zeyun.shortlink.admin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBloomFilter;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 用户接口实现类
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDO> implements UserService {

	private final RBloomFilter<String> userRegisterCachePenetrationBloomFilter;

	@Override
	public UserRespDTO getUserByUsername(String username) {

		LambdaQueryWrapper<UserDO> queryWrapper = new LambdaQueryWrapper<UserDO>()
				.eq(UserDO::getUsername, username);
		UserDO userDO = baseMapper.selectOne(queryWrapper);
		if (userDO == null) throw new ClientException(UserErrorCodeEnum.USER_NULL);

		UserRespDTO userRespDTO = new UserRespDTO();
		BeanUtils.copyProperties(userDO, userRespDTO);
		return userRespDTO;

	}

	@Override
	public Boolean hasUsername(String username) {
		return userRegisterCachePenetrationBloomFilter.contains(username);
	}
}
