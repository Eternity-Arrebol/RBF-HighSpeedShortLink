package com.zeyun.shortlink.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.shortlink.admin.common.convention.exception.ClientException;
import com.zeyun.shortlink.admin.common.enums.UserErrorCodeEnum;
import com.zeyun.shortlink.admin.dao.entity.UserDO;
import com.zeyun.shortlink.admin.dao.mapper.UserMapper;
import com.zeyun.shortlink.admin.dto.req.GroupSaveReqDTO;
import com.zeyun.shortlink.admin.dto.req.UserLoginReqDTO;
import com.zeyun.shortlink.admin.dto.req.UserRegisterReqDTO;
import com.zeyun.shortlink.admin.dto.req.UserUpdateReqDTO;
import com.zeyun.shortlink.admin.dto.resp.UserLoginRespDTO;
import com.zeyun.shortlink.admin.dto.resp.UserRespDTO;
import com.zeyun.shortlink.admin.service.GroupService;
import com.zeyun.shortlink.admin.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.util.HashMap;

import static com.zeyun.shortlink.admin.common.constant.RedisCacheConstant.LOCK_USER_LOGIN_KEY;
import static com.zeyun.shortlink.admin.common.constant.RedisCacheConstant.LOCK_USER_REGISTER_KEY;
import static com.zeyun.shortlink.admin.common.enums.UserErrorCodeEnum.USER_ALREADY_LOGIN;
import static com.zeyun.shortlink.admin.common.enums.UserErrorCodeEnum.USER_NULL;

/**
 * 用户接口实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDO> implements UserService {

	private final RBloomFilter<String> userRegisterCachePenetrationBloomFilter;
	private final RedissonClient redissonClient;
	private final StringRedisTemplate redisTemplate;
	private final GroupService groupService;

	@Override
	public UserRespDTO getUserByUsername(String username) {

		LambdaQueryWrapper<UserDO> queryWrapper = new LambdaQueryWrapper<UserDO>()
				.eq(UserDO::getUsername, username);
		UserDO userDO = baseMapper.selectOne(queryWrapper);
		if (userDO == null) throw new ClientException(USER_NULL);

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
			// 设置有一个默认分组
			groupService.saveGroup(requestParam.getUsername(),new GroupSaveReqDTO("默认分组"));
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

	@Override
	public UserLoginRespDTO login(UserLoginReqDTO requestParam) {
		// 登录先进行判断是否登录
		if (Boolean.TRUE.equals(redisTemplate.hasKey(LOCK_USER_LOGIN_KEY + requestParam.getUsername()))) {
			throw new ClientException(USER_ALREADY_LOGIN);
		}
		LambdaQueryWrapper<UserDO> queryWrapper = new LambdaQueryWrapper<UserDO>()
				.eq(UserDO::getUsername, requestParam.getUsername())
				.eq(UserDO::getPassword, requestParam.getPassword())
				.eq(UserDO::getDelFlag, 0);

		UserDO userDO = baseMapper.selectOne(queryWrapper);
		if (userDO == null) {
			throw new ClientException(USER_NULL);
		}
		// 假设uuid作为token
		String uuid = UUID.randomUUID().toString();
		/*
		 * 将用户信息和token存入redis中，并设置过期时间
		 * 返回token
		 */
		HashMap<String, Object> map = new HashMap<>();
		map.put("token", uuid);
		map.put("user", JSON.toJSONString(userDO));
		redisTemplate.opsForHash().putAll(LOCK_USER_LOGIN_KEY + userDO.getUsername(), map);
		redisTemplate.expire(LOCK_USER_LOGIN_KEY + userDO.getUsername(), 30, java.util.concurrent.TimeUnit.MINUTES);
		return new UserLoginRespDTO(uuid);
	}

	@Override
	public Boolean checkLogin(String username, String token) {
		if (redisTemplate == null || username == null || token == null) {
			throw new ClientException("传入属性有空值");
		}
		Object redisToken = redisTemplate.opsForHash().get(LOCK_USER_LOGIN_KEY + username, "token");
		if (redisToken == null) {
			return false;
		}
		// 使用安全的字符串比较方法
		return MessageDigest.isEqual(token.getBytes(), redisToken.toString().getBytes());
	}

	@Override
	public void logout(String username, String token) {
		// 先检查用户是否登录
		if (!Boolean.TRUE.equals(checkLogin(username, token))) {
			throw new ClientException("用户未登录");
		}
		redisTemplate.delete(LOCK_USER_LOGIN_KEY + username);
	}
}
