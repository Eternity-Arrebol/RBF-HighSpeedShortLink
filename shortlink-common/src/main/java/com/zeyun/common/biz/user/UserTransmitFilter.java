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
						JSONObject entries = JwtUtil.parseToken(token);
						// 从token中获取用户id
						Long userId = entries.get("uid", Long.class);
						String username = entries.get("username", String.class);
						
						// 验证 Redis 中是否存在该用户（检查登录状态）
						// 注意：我们在 UserServiceImpl 中存储 Key 的格式是 "short-link:login:%s" (username)
						String redisKey = String.format(RedisKeyConstant.USER_LOGIN_KEY, username);
						String userInfoJson = stringRedisTemplate.opsForValue().get(redisKey);
						
						if (StrUtil.isBlank(userInfoJson)) {
							// Redis 中不存在，说明用户未登录或已退出
							// 可以选择在这里抛出异常或仅不设置 UserContext，交由后续逻辑处理
						} else {
							UserContext.setUser(new UserInfo(userId, username));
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
