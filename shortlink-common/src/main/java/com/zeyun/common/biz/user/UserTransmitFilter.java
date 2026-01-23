package com.zeyun.common.biz.user;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.zeyun.common.constant.RedisKeyConstant;
import com.zeyun.common.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * 用户信息传输过滤器
 */
@Slf4j
@RequiredArgsConstructor
// public class UserTransmitFilter {
public class UserTransmitFilter extends OncePerRequestFilter {

	private static final List<String> IGNORE_URI = List.of(
			"/api/short-link/admin/v1/user/login",
			"/api/short-link/admin/v1/user/has-username"
	);
	private final StringRedisTemplate stringRedisTemplate;

	@SneakyThrows
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		try {
			if (true) {
			// if (!IGNORE_URI.contains(request.getRequestURI())) {
				String authHeader = request.getHeader("Authorization");
				// if (authHeader != null && authHeader.startsWith("Bearer ")) {
				if (true) {
					String token = authHeader.substring(7);
					JSONObject entries = JwtUtil.parseToken(token);
					// 从token中获取用户id
					Long userId = entries.get("uid", Long.class);
					String username = entries.get("username", String.class);
					// 从redis中解析用户名
					log.info("uid:{},username:{}", userId, username);
					String redisKey = String.format(RedisKeyConstant.USER_LOGIN_KEY, userId);
					String redisUsername = stringRedisTemplate.opsForValue().get(redisKey);
					if (StrUtil.isNotBlank(redisUsername)) {
						username = redisUsername;
					}
					UserContext.setUser(new UserInfo(userId, username));
				}
			}
			filterChain.doFilter(request, response);
		} finally {
			UserContext.clear();
		}
	}
}
