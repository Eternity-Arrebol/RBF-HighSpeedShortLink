package com.zeyun.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.admin.service.UserService;
import com.zeyun.model.dao.entity.UserDO;
import com.zeyun.model.dao.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl
		extends ServiceImpl<UserMapper, UserDO>
		implements UserService {
}
