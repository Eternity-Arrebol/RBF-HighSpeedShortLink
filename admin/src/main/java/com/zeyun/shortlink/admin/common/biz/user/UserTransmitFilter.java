package com.zeyun.shortlink.admin.common.biz.user;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.zeyun.shortlink.admin.common.convention.exception.ClientException;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static com.zeyun.shortlink.admin.common.constant.RedisCacheConstant.LOCK_USER_LOGIN_KEY;
import static com.zeyun.shortlink.admin.common.enums.UserErrorCodeEnum.USER_TOKEN_FAIL;

/**
 * 用户信息传输过滤器
 */
@RequiredArgsConstructor
public class UserTransmitFilter implements Filter {

	private final StringRedisTemplate stringRedisTemplate;

	private static final List<String> ignoreUrls = List.of("/api/short-link/v1/user/login", "/api/short-link/admin" +
			"/v1" +
			"/user/has-username");

	@Override
	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
		HttpServletRequest httpServletRequest = (HttpServletRequest) servletRequest;

		String requestURI = httpServletRequest.getRequestURI();
		if (!ignoreUrls.contains(requestURI)) {

			String method = httpServletRequest.getMethod();
			if (!(Objects.equals(requestURI, "/api/short-link/v1/user")) && Objects.equals("POST", method)) {
				String username = httpServletRequest.getHeader("username");
				String token = httpServletRequest.getHeader("token");

				if (StrUtil.isAllBlank(username, token)) {
					throw new ClientException(USER_TOKEN_FAIL);
				}

				// 校验token
				String redisToken =
						Objects.requireNonNull(stringRedisTemplate.opsForHash().get(LOCK_USER_LOGIN_KEY + username,
								"token"
						)).toString();
				if (Objects.equals(redisToken, token)) {
					Object userInfoJsonStr =
							Objects.requireNonNull(stringRedisTemplate.opsForHash().get(LOCK_USER_LOGIN_KEY + username,
									"user"));

					UserInfoDTO userInfoDTO = JSON.parseObject(userInfoJsonStr.toString(), UserInfoDTO.class);
					UserContext.setUser(userInfoDTO);
				} else throw new ClientException(USER_TOKEN_FAIL);

			}
		}
		try {
			filterChain.doFilter(servletRequest, servletResponse);
		} finally {
			UserContext.removeUser();
		}
	}
}