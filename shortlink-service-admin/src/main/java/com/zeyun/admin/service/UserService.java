package com.zeyun.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeyun.model.dao.entity.UserDO;
import com.zeyun.model.dto.req.UserLoginReqDTO;
import com.zeyun.model.dto.req.UserRegisterReqDTO;
import com.zeyun.model.dto.req.UserUpdateReqDTO;
import com.zeyun.model.dto.req.UserUpdatePasswordReqDTO;
import com.zeyun.model.dto.resp.UserLoginRespDTO;
import com.zeyun.model.dto.resp.UserProfileRespDTO;

/**
 * 用户逻辑层
 */
public interface UserService extends IService<UserDO> {

    /**
     * 用户登录
     *
     * @param requestParam 登录请求参数
     * @return 用户返回参数
     */
    UserLoginRespDTO login(UserLoginReqDTO requestParam);

    /**
     * 用户注册
     *
     * @param requestParam 注册请求参数
     */
    void register(UserRegisterReqDTO requestParam);

    /**
     * 修改用户信息
     *
     * @param requestParam 修改用户信息请求参数
     */
    void update(UserUpdateReqDTO requestParam);

    /**
     * 退出登录
     *
     * @param username 用户名
     * @param token    Token
     */
    void logout(String username, String token);

    UserProfileRespDTO profile(String username);

    void updatePassword(UserUpdatePasswordReqDTO requestParam);
}
