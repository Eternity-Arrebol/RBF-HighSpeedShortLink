package com.zeyun.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.crypto.SecureUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeyun.admin.service.UserService;
import com.zeyun.common.constant.RedisKeyConstant;
import com.zeyun.common.exception.ServiceException;
import com.zeyun.common.result.errorcode.BaseErrorCode;
import com.zeyun.common.util.JwtUtil;
import com.zeyun.model.dao.entity.UserDO;
import com.zeyun.model.dao.mapper.UserMapper;
import com.zeyun.model.dto.req.UserLoginReqDTO;
import com.zeyun.model.dto.req.UserRegisterReqDTO;
import com.zeyun.model.dto.req.UserUpdatePasswordReqDTO;
import com.zeyun.model.dto.req.UserUpdateReqDTO;
import com.zeyun.model.dto.resp.UserLoginRespDTO;
import com.zeyun.model.dto.resp.UserProfileRespDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

/**
 * 用户逻辑层实现
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDO> implements UserService {

    private final StringRedisTemplate stringRedisTemplate;

    private static final long LOGIN_TTL_SECONDS = TimeUnit.DAYS.toSeconds(2);

    private static final DefaultRedisScript<Long> LOGIN_SCRIPT = new DefaultRedisScript<>(
            """
            local key = KEYS[1]
            local id = ARGV[1]
            local username = ARGV[2]
            local ttlSeconds = tonumber(ARGV[3])

            local val = redis.call('GET', key)
            local obj
            if val and string.len(val) > 0 then
              obj = cjson.decode(val)
            else
              obj = {}
            end

            obj['id'] = tonumber(id)
            obj['username'] = username

            local cnt = obj['onlineCount']
            if not cnt then cnt = 0 end
            cnt = cnt + 1
            obj['onlineCount'] = cnt

            redis.call('SET', key, cjson.encode(obj))
            redis.call('EXPIRE', key, ttlSeconds)
            return cnt
            """,
            Long.class
    );

    private static final DefaultRedisScript<Long> LOGOUT_SCRIPT = new DefaultRedisScript<>(
            """
            local key = KEYS[1]
            local ttlSeconds = tonumber(ARGV[1])

            local val = redis.call('GET', key)
            if not val or string.len(val) == 0 then
              return 0
            end

            local obj = cjson.decode(val)
            local cnt = obj['onlineCount']
            if not cnt then cnt = 0 end
            cnt = cnt - 1

            if cnt <= 0 then
              redis.call('DEL', key)
              return 0
            end

            obj['onlineCount'] = cnt
            redis.call('SET', key, cjson.encode(obj))
            redis.call('EXPIRE', key, ttlSeconds)
            return cnt
            """,
            Long.class
    );

    @Override
    public UserLoginRespDTO login(UserLoginReqDTO requestParam) {
        LambdaQueryWrapper<UserDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserDO::getUsername, requestParam.getUsername())
                .eq(UserDO::getPassword, SecureUtil.md5(requestParam.getPassword()));
        UserDO userDO = baseMapper.selectOne(queryWrapper);
        if (userDO == null) {
            throw new ServiceException(BaseErrorCode.USER_NOT_EXIST_OR_PASSWORD_ERROR);
        }

        // 生成Token
        String token = JwtUtil.generateToken(String.valueOf(userDO.getId()), userDO.getUsername());

        // 存入 Redis（仅维护一个 key，json 内含 onlineCount）
        String userKey = String.format(RedisKeyConstant.USER_LOGIN_KEY, userDO.getUsername());
        Long onlineCount = stringRedisTemplate.execute(
                LOGIN_SCRIPT,
                Collections.singletonList(userKey),
                String.valueOf(userDO.getId()),
                userDO.getUsername(),
                String.valueOf(LOGIN_TTL_SECONDS)
        );

        return UserLoginRespDTO.builder()
                .id(userDO.getId())
                .username(userDO.getUsername())
                .realName(userDO.getNickName())
                .token(token)
                .build();
    }

    @Override
    public void register(UserRegisterReqDTO requestParam) {
        LambdaQueryWrapper<UserDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserDO::getUsername, requestParam.getUsername());
        if (baseMapper.selectCount(queryWrapper) > 0) {
            throw new ServiceException(BaseErrorCode.USER_EXIST);
        }

        UserDO userDO = BeanUtil.copyProperties(requestParam, UserDO.class);
        userDO.setPassword(SecureUtil.md5(requestParam.getPassword()));
        userDO.setNickName(requestParam.getRealName());
        userDO.setStatus(0); // 正常

        baseMapper.insert(userDO);
    }

    @Override
    public void update(UserUpdateReqDTO requestParam) {
        // 更新数据库
        LambdaUpdateWrapper<UserDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UserDO::getUsername, requestParam.getUsername());
        UserDO userDO = new UserDO();
        userDO.setNickName(requestParam.getRealName());
        // 手机号和邮箱目前 DO 还没加，暂时不更新，预留
        // userDO.setPhone(requestParam.getPhone());
        // userDO.setMail(requestParam.getMail());
        baseMapper.update(userDO, updateWrapper);

        // 更新 Redis 缓存
        // 注意：这里需要重新查询一次完整的 UserDO，因为 Update Wrapper 无法返回最新对象
        UserDO fullUserDO = baseMapper.selectOne(new LambdaQueryWrapper<UserDO>().eq(UserDO::getUsername, requestParam.getUsername()));
        String userKey = String.format(RedisKeyConstant.USER_LOGIN_KEY, requestParam.getUsername());
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(userKey))) {
            String userInfoJson = stringRedisTemplate.opsForValue().get(userKey);
            if (userInfoJson != null) {
                JSONObject loginInfo = JSON.parseObject(userInfoJson);
                loginInfo.put("id", fullUserDO.getId());
                loginInfo.put("username", fullUserDO.getUsername());
                stringRedisTemplate.opsForValue().set(userKey, loginInfo.toJSONString(), 2, TimeUnit.DAYS);
            }
        }
    }

    @Override
    public void logout(String username, String token) {
        String userKey = String.format(RedisKeyConstant.USER_LOGIN_KEY, username);
        stringRedisTemplate.execute(
                LOGOUT_SCRIPT,
                Collections.singletonList(userKey),
                String.valueOf(LOGIN_TTL_SECONDS)
        );
    }

    @Override
    public UserProfileRespDTO profile(String username) {
        UserDO userDO = baseMapper.selectOne(new LambdaQueryWrapper<UserDO>().eq(UserDO::getUsername, username));
        if (userDO == null) {
            throw new ServiceException(BaseErrorCode.USER_NOT_EXIST);
        }

        String userKey = String.format(RedisKeyConstant.USER_LOGIN_KEY, username);
        Integer onlineCount = 0;
        String userInfoJson = stringRedisTemplate.opsForValue().get(userKey);
        if (userInfoJson != null) {
            JSONObject loginInfo = JSON.parseObject(userInfoJson);
            Integer count = loginInfo.getInteger("onlineCount");
            if (count != null) {
                onlineCount = count;
            }
        }

        return UserProfileRespDTO.builder()
                .id(userDO.getId())
                .username(userDO.getUsername())
                .realName(userDO.getNickName())
                .createTime(userDO.getCreateTime() != null ? DateUtil.formatDateTime(userDO.getCreateTime()) : null)
                .onlineCount(onlineCount)
                .build();
    }

    @Override
    public void updatePassword(UserUpdatePasswordReqDTO requestParam) {
        LambdaQueryWrapper<UserDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserDO::getUsername, requestParam.getUsername())
                .eq(UserDO::getPassword, SecureUtil.md5(requestParam.getOldPassword()));
        UserDO userDO = baseMapper.selectOne(queryWrapper);
        if (userDO == null) {
            throw new ServiceException(BaseErrorCode.USER_NOT_EXIST_OR_PASSWORD_ERROR);
        }

        LambdaUpdateWrapper<UserDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UserDO::getUsername, requestParam.getUsername());
        UserDO updateDO = new UserDO();
        updateDO.setPassword(SecureUtil.md5(requestParam.getNewPassword()));
        baseMapper.update(updateDO, updateWrapper);
    }
}
