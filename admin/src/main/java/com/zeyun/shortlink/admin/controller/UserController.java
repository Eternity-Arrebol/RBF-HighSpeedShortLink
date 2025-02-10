package com.zeyun.shortlink.admin.controller;

import cn.hutool.core.bean.BeanUtil;
import com.zeyun.shortlink.admin.common.convention.result.Result;
import com.zeyun.shortlink.admin.common.convention.result.Results;
import com.zeyun.shortlink.admin.dto.req.UserLoginReqDTO;
import com.zeyun.shortlink.admin.dto.req.UserRegisterReqDTO;
import com.zeyun.shortlink.admin.dto.req.UserUpdateReqDTO;
import com.zeyun.shortlink.admin.dto.resp.UserActualRespDTO;
import com.zeyun.shortlink.admin.dto.resp.UserLoginRespDTO;
import com.zeyun.shortlink.admin.dto.resp.UserRespDTO;
import com.zeyun.shortlink.admin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制层
 */
@RestController
@RequiredArgsConstructor // 构造器注入
public class UserController {

	private final UserService userService;

	/**
	 * 根据用户名查询用户信息
	 */
	@GetMapping("/api/short-link/admin/v1/user/{username}")
	public Result<UserRespDTO> getUserByUsername(@PathVariable("username") String username) {
		return Results.success(userService.getUserByUsername(username));
	}

	/**
	 * 根据用户名查询用户无脱敏信息
	 */
	@GetMapping("/api/short-link/admin/v1/actual/user/{username}")
	public Result<UserActualRespDTO> getActualUserByUsername(@PathVariable("username") String username) {
		return Results.success(BeanUtil.toBean(userService.getUserByUsername(username), UserActualRespDTO.class));
	}

	/**
	 * 查询用户名是否存在
	 */
	@GetMapping("/api/short-link/admin/v1/user/has-username")
	public Result<Boolean> existUsername(@RequestParam("username") String username) {
		return Results.success(userService.existUsername(username));
	}

	/**
	 * 注册用户
	 */
	@PostMapping("/api/short-link/admin/v1/user/register")
	public Result<Void> register(@RequestBody UserRegisterReqDTO requestParam) {
		userService.register(requestParam);
		return Results.success();
	}

	/**
	 * 修改用户
	 */
	@PutMapping("/api/short-link/admin/v1/user")
	public Result<Void> update(@RequestBody UserUpdateReqDTO requestParam) {
		userService.update(requestParam);
		return Results.success();
	}

	/**
	 * 用户登录
	 */
	@PostMapping("/api/short-link/admin/v1/user/login")
	public Result<UserLoginRespDTO> login(@RequestBody UserLoginReqDTO requestParam) {
		UserLoginRespDTO result = userService.login(requestParam);
		return Results.success(result);
	}

	/**
	 * 检查用户是否登录
	 */
	@GetMapping("/api/short-link/admin/v1/user/check-login")
	public Result<Boolean> checkLogin(@RequestParam String username, @RequestParam String token) {
		return Results.success(userService.checkLogin(username, token));
	}

	/**
	 * 用户退出登录
	 */
	@GetMapping("/api/short-link/admin/v1/user/logout")
	public Result<Void> logout(@RequestParam String username, @RequestParam String token) {
		userService.logout(username, token);
		return Results.success();
	}
}
