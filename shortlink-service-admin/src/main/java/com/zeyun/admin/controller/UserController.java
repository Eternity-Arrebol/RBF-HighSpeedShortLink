package com.zeyun.admin.controller;

import com.zeyun.admin.service.UserService;
import com.zeyun.common.result.R;
import com.zeyun.model.dto.req.UserLoginReqDTO;
import com.zeyun.model.dto.req.UserRegisterReqDTO;
import com.zeyun.model.dto.req.UserUpdateReqDTO;
import com.zeyun.model.dto.req.UserUpdatePasswordReqDTO;
import com.zeyun.model.dto.resp.UserLoginRespDTO;
import com.zeyun.model.dto.resp.UserProfileRespDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户控制层
 */
@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/api/short-link/admin/v1/user/login")
    public R<UserLoginRespDTO> login(@RequestBody UserLoginReqDTO requestParam) {
        return R.success(userService.login(requestParam));
    }

    /**
     * 用户注册
     */
    @PostMapping("/api/short-link/admin/v1/user/register")
    public R<Void> register(@RequestBody UserRegisterReqDTO requestParam) {
        userService.register(requestParam);
        return R.success();
    }

    /**
     * 修改用户信息
     */
    @PostMapping("/api/short-link/admin/v1/user/update")
    public R<Void> update(@RequestBody UserUpdateReqDTO requestParam) {
        userService.update(requestParam);
        return R.success();
    }

    /**
     * 退出登录
     */
    @PostMapping("/api/short-link/admin/v1/user/logout")
    public R<Void> logout(@RequestParam("username") String username, @RequestParam("token") String token) {
        userService.logout(username, token);
        return R.success();
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/api/short-link/admin/v1/user/profile")
    public R<UserProfileRespDTO> profile(@RequestParam("username") String username) {
        return R.success(userService.profile(username));
    }

    /**
     * 修改密码
     */
    @PostMapping("/api/short-link/admin/v1/user/password/update")
    public R<Void> updatePassword(@RequestBody UserUpdatePasswordReqDTO requestParam) {
        userService.updatePassword(requestParam);
        return R.success();
    }
}
