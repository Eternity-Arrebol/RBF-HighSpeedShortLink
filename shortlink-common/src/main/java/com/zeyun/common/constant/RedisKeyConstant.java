package com.zeyun.common.constant;

/**
 * Redis Key 常量类
 */
public class RedisKeyConstant {

	/**
	 * 短链接跳转前缀 Key
	 */
	public static final String GOTO_SHORT_LINK_KEY = "short-link:goto:%s";

	/**
	 * 删除短链接锁标识
	 */
	public static final String SHORT_LINK_DELETE_LOCK_KEY = "short-link:lock:delete-link:%s";

	/**
	 * 用户登录缓存标识
	 */
	public static final String USER_LOGIN_KEY = "short-link:login:%s";

	/**
	 * 短链接不存在跳转缓存标识
	 */
	public static final String GOTO_IS_NULL_SHORT_LINK_KEY = "short-link:is-null:goto:%s";

	/**
	 * 短链接跳转锁标识
	 */
	public static final String LOCK_GOTO_SHORT_LINK_KEY = "short-link:lock:goto:%s";

	/**
	 * 首页仪表盘统计缓存标识（按用户和日期分区）
	 */
	public static final String STATS_DASHBOARD_KEY = "short-link:stats:dashboard:%s:%s";
}
