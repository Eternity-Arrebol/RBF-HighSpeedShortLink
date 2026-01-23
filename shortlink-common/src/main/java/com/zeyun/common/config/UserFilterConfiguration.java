package com.zeyun.common.config;

import com.zeyun.common.biz.user.UserTransmitFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 用户配置类
 */
@Configuration
public class UserFilterConfiguration {

	/**
	 * 注册用户传递过滤器
	 */
	@Bean
	public FilterRegistrationBean<UserTransmitFilter> globalUserTransmitFilter(StringRedisTemplate stringRedisTemplate) {
		FilterRegistrationBean<UserTransmitFilter> registration = new FilterRegistrationBean<>();
		registration.setFilter(new UserTransmitFilter(stringRedisTemplate));
		registration.addUrlPatterns("/*");
		registration.setOrder(0);
		return registration;
	}
}
