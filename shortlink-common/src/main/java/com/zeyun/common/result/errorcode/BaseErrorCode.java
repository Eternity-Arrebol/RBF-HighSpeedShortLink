package com.zeyun.common.result.errorcode;

import lombok.Getter;

/**
 * 阿里统一业务状态码枚举
 * ====================
 * 状态码规则：A-BB-CCC
 * A：
 * 0 - 成功
 * 1 - 客户端异常
 * 2 - 用户端异常
 * 3 - 第三方服务异常
 * ====================
 * BB：二级模块标识（当前先统一为 00）
 * 后期可以扩展为：
 * 01：用户模块
 * 02：短链接模块
 * 03：统计模块
 * ====================
 * CCC：具体错误编号
 */
@Getter
public enum BaseErrorCode {

	/* ==================== 成功 ==================== */
	SUCCESS("0_00_000", "success"),
	SUCCESS_UPDATE("0_00_000", "success update"),
	SUCCESS_DELETE("0_00_000", "success delete"),
	SUCCESS_CREATE("0_00_000", "success create"),
	SUCCESS_ACQUIRE("0_00_000", "success acquire"),

	/* ==================== 服务端异常（1_xxxx） ==================== */
	UNKNOWN_SERVER_ERROR("1_00_000", "unknown server error"),
	/* --------------------- 服务端 请求异常（1_01xxx） --------------------- */
	PARAM_ERROR("1_01_001", "parameter error"),
	REQUEST_METHOD_NOT_SUPPORTED("1_01_002", "request method not supported"),
	REQUEST_TOO_FREQUENT("1_01_003", "request too frequent"),
	/* --------------------- 服务端 响应异常（1_02xxx） --------------------- */
	RESPONSE_ERROR("1_02_001", "response error"),
	RESPONSE_TIMEOUT("1_02_002", "response timeout"),
	/* --------------------- 服务端 验证异常（1_03xxx） --------------------- */
	USER_VERIFY_ERROR("1_03_001", "user verify error"),
	USER_VERIFY_TIMEOUT("1_03_002", "user verify timeout"),
	/* --------------------- 服务端 登录异常（1_04xxx） --------------------- */
	USER_LOGIN_ERROR("1_04_001", "user login error"),
	/* --------------------- 服务端 业务异常（1_05xxx） --------------------- */
	FREQUENT_GENERATE_LINKS("1_05_001", "frequent generate links"),
	REPEAT_GENERATE_LINKS("1_05_002", "repeat generate links"),

	/* ==================== 用户端异常（2_xxxx） ==================== */
	UNKNOWN_CLIENT_ERROR("2_00_000", "unknown client error"),
	/* --------------------- 用户登录异常（2_01xxx） --------------------- */
	USER_NOT_LOGIN("2_01_001", "user not login"),
	USER_DISABLED("2_01_002", "user disabled"),
	USER_NO_PERMISSION("2_01_003", "no permission"),
	/* --------------------- 用户注册异常（2_02xxx） --------------------- */
	USER_NOT_EXIST("2_02_001", "user not exist"),
	USER_PASSWORD_ERROR("2_02_002", "user password error"),
	USER_NOT_ACTIVATED("2_02_003", "user not activated"),
	USER_EXIST("2_02_004", "user exist"),
	USER_NOT_EXIST_OR_PASSWORD_ERROR("2_02_005", "user not exist or password error"),
	/* --------------------- 用户端 请求异常（2_03xxx） --------------------- */
	USER_PARAM_ERROR("2_03_001", "user parameter error"),
	/* --------------------- 用户端 业务异常（2_05xxx） --------------------- */
	NOT_EXIST_LINKS("2_05_001", "links does not exist"),
	TIME_OUT_OF_RANGE("2_05_001", "time out of range"),

	/* ==================== 第三方服务异常（3_xxxx） ==================== */
	THIRD_PARTY_SERVICE_ERROR("3_00_001", "third party service error"),

	/* --------------------- mysql数据库异常（3_01xxx） --------------------- */
	MYSQL_DATABASE_ERROR("3_01_001", "mysql service error"),
	MYSQL_INSERT_ERROR("3_01_002", "mysql insert error"),
	MYSQL_UPDATE_ERROR("3_01_003", "mysql update error"),
	MYSQL_DELETE_ERROR("3_01_004", "mysql delete error"),
	/* --------------------- redis数据库异常（3_02xxx） --------------------- */
	REDIS_CACHE_ERROR("3_02_001", "redis service error"),
	/* --------------------- mq数据库异常（3_03xxx） --------------------- */
	MQ_SERVICE_DELAY_ERROR("3_03_001", "mq delay send service error"),
	;


	/**
	 * 业务状态码
	 */
	private final String code;

	/**
	 * 状态描述
	 */
	private final String msg;

	BaseErrorCode(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}
}
