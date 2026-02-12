package com.zeyun.shortlink.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeyun.shortlink.admin.dao.entity.UserDO;
import com.zeyun.shortlink.admin.dto.req.UserLoginReqDTO;
import com.zeyun.shortlink.admin.dto.req.UserRegisterReqDTO;
import com.zeyun.shortlink.admin.dto.req.UserUpdateReqDTO;
import com.zeyun.shortlink.admin.dto.resp.UserLoginRespDTO;
import com.zeyun.shortlink.admin.dto.resp.UserRespDTO;
import org.springframework.web.bind.annotation.RequestBody;

public interface UserService extends IService<UserDO> {

	/**
	 * 根据用户名查询用户信息
	 *
	 * @param username 用户名
	 * @return 用户返回实体
	 */
	UserRespDTO getUserByUsername(String username);

	/**
	 * 判断用户名是否存在
	 *
	 * @param username 用户名
	 * @return true 存在/false 不存在
	 */
	Boolean existUsername(String username);

	/**
	 * 注册用户
	 *
	 * @param requestParam 注册请求参数
	 */
	void register(UserRegisterReqDTO requestParam);

	/**
	 * 根据用户名修改用户
	 *
	 * @param requestParam 修改请求参数
	 */
	void update(@RequestBody UserUpdateReqDTO requestParam);

	/**
	 * 用户登录
	 *
	 * @param requestParam 用户登录请求参数
	 * @return 用户登录返回参数
	 */
	UserLoginRespDTO login(UserLoginReqDTO requestParam);

	/**
	 * 检查用户登录状态
	 *
	 * @param username 用户名
	 * @param token    token
	 * @return true 登录/false 未登录
	 */
	Boolean checkLogin(String username, String token);

	/**
	 * 用户退出登录
	 *
	 * @param username 用户名
	 * @param token    token
	 */
	void logout(String username, String token);
}
