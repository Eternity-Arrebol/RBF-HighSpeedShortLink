package com.zeyun.shortlink.admin.common.biz.user;

import com.alibaba.fastjson2.JSON;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.io.IOException;
import java.util.Objects;

import static com.zeyun.shortlink.admin.common.constant.RedisCacheConstant.LOCK_USER_LOGIN_KEY;

/**
 * 用户信息传输过滤器
 */
@RequiredArgsConstructor
public class UserTransmitFilter implements Filter {

	private final StringRedisTemplate stringRedisTemplate;

	@Override
	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
		HttpServletRequest httpServletRequest = (HttpServletRequest) servletRequest;

		String requestURI = httpServletRequest.getRequestURI();
		if (!(Objects.equals(requestURI, "/api/short-link/v1/user/login") || Objects.equals(requestURI, "/api/short" +
				"-link/v1/user"))) {
			String username = httpServletRequest.getHeader("username");
			String token = httpServletRequest.getHeader("token");
			// 校验token
			String redisToken =
					Objects.requireNonNull(stringRedisTemplate.opsForHash().get(LOCK_USER_LOGIN_KEY + username, "token"
					)).toString();
			if (Objects.equals(redisToken, token)) {
				Object userInfoJsonStr =
						Objects.requireNonNull(stringRedisTemplate.opsForHash().get(LOCK_USER_LOGIN_KEY + username,
								"user"));

				UserInfoDTO userInfoDTO = JSON.parseObject(userInfoJsonStr.toString(), UserInfoDTO.class);
				UserContext.setUser(userInfoDTO);
			}

		}
		try {
			filterChain.doFilter(servletRequest, servletResponse);
		} finally {
			UserContext.removeUser();
		}
	}
}