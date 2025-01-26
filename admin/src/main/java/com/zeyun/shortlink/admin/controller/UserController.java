package com.zeyun.shortlink.admin.controller;

import com.zeyun.shortlink.admin.common.convention.result.Result;
import com.zeyun.shortlink.admin.dto.resp.UserRespDTO;
import com.zeyun.shortlink.admin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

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
	@GetMapping("/api/short-link/v1/user/{username}")
	public Result<UserRespDTO> getUserByUsername(@PathVariable("username") String username) {

		return new Result<UserRespDTO>().setCode("0").setData(userService.getUserByUsername(username));
	}
}
