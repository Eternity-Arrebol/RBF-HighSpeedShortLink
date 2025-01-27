package com.zeyun.shortlink.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.shortlink.admin.common.convention.exception.ClientException;
import com.zeyun.shortlink.admin.common.enums.UserErrorCodeEnum;
import com.zeyun.shortlink.admin.dao.entity.UserDO;
import com.zeyun.shortlink.admin.dao.mapper.UserMapper;
import com.zeyun.shortlink.admin.dto.req.UserRegisterReqDTO;
import com.zeyun.shortlink.admin.dto.req.UserUpdateReqDTO;
import com.zeyun.shortlink.admin.dto.resp.UserRespDTO;
import com.zeyun.shortlink.admin.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import static com.zeyun.shortlink.admin.common.constant.RedisCacheConstant.LOCK_USER_REGISTER_KEY;

/**
 * 用户接口实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDO> implements UserService {

	private final RBloomFilter<String> userRegisterCachePenetrationBloomFilter;
	private final RedissonClient redissonClient;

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
	public Boolean existUsername(String username) {
		// return userRegisterCachePenetrationBloomFilter.contains(username);
		if (userRegisterCachePenetrationBloomFilter.contains(username)) {
			return true;
		}
		return baseMapper.selectCount(new LambdaQueryWrapper<UserDO>().eq(UserDO::getUsername, username)) > 0;
	}

	@Override
	public void register(UserRegisterReqDTO requestParam) {
		RLock lock = redissonClient.getLock(LOCK_USER_REGISTER_KEY + requestParam.getUsername());

		try {
			if (!lock.tryLock()) {
				throw new ClientException(UserErrorCodeEnum.USER_SAVE_ERROR);
			}
			if (existUsername(requestParam.getUsername())) {
				throw new ClientException(UserErrorCodeEnum.USER_NAME_EXIST);
			}
			UserDO userDO = BeanUtil.toBean(requestParam, UserDO.class);
			boolean isSuccess = save(userDO);
			if (!isSuccess) throw new ClientException(UserErrorCodeEnum.USER_SAVE_ERROR);
			userRegisterCachePenetrationBloomFilter.add(requestParam.getUsername());
		} catch (Exception e) {
			log.error("捕获了异常:{}", e.getMessage());
			throw new ClientException(UserErrorCodeEnum.USER_SAVE_ERROR);
		} finally {
			if (lock.isHeldByCurrentThread()) lock.unlock();
		}
	}

	@Override
	public void update(UserUpdateReqDTO requestParam) {
		// TODO: 2025/1/27 验证修改的用户是否为当前的登录用户，避免修改其他人信息 
		LambdaUpdateWrapper<UserDO> updateWrapper = new LambdaUpdateWrapper<UserDO>()
				.eq(UserDO::getUsername, requestParam.getUsername());
		baseMapper.update(BeanUtil.toBean(requestParam, UserDO.class), updateWrapper);
	}
}
