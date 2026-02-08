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
public class UserTransmitFilter extends OncePerRequestFilter {

	private static final List<String> IGNORE_URI = List.of(
			"/api/short-link/admin/v1/user/login",
			"/api/short-link/admin/v1/user/register"
	);
	private final StringRedisTemplate stringRedisTemplate;

	@SneakyThrows
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		try {
			if (!IGNORE_URI.contains(request.getRequestURI())) {
				String token = request.getHeader("Authorization");
				if (StrUtil.isNotBlank(token)) {
					try {
						if (JwtUtil.verifyToken(token)) {
							JSONObject entries = JwtUtil.parseToken(token);
							Long userId = entries.get("uid", Long.class);
							String username = entries.get("username", String.class);

							String redisKey = String.format(RedisKeyConstant.USER_LOGIN_KEY, username);
							String userInfoJson = stringRedisTemplate.opsForValue().get(redisKey);

							if (StrUtil.isNotBlank(userInfoJson)) {
								UserContext.setUser(new UserInfo(userId, username));
							}
						}
					} catch (Exception e) {
						// Token 解析失败或 Redis 连接失败，忽略，不阻塞请求
						log.warn("Token validation failed: {}", e.getMessage());
					}
				}
			}
			filterChain.doFilter(request, response);
		} finally {
			UserContext.clear();
		}
	}
}
