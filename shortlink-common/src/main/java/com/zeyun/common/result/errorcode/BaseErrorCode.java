package com.zeyun.common.result.errorcode;

import lombok.Getter;

/**
 * 阿里统一业务状态码枚举
 * ====================
 * 状态码规则：A-BB-CCC
 * A：
 *  0 - 成功
 *  1 - 客户端异常
 *  2 - 用户端异常
 *  3 - 第三方服务异常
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

    /* ==================== 客户端异常（1_xxxx） ==================== */

    PARAM_ERROR("1_00_001", "parameter error"),
    REQUEST_METHOD_NOT_SUPPORTED("1_00_002", "request method not supported"),
    REQUEST_TOO_FREQUENT("1_00_003", "request too frequent"),

    /* ==================== 用户端异常（2_xxxx） ==================== */

    /* --------------------- 用户登录异常（2_01xxx） --------------------- */
    USER_NOT_LOGIN("2_01_001", "user not login"),
    USER_DISABLED("2_01_002", "user disabled"),
    USER_NO_PERMISSION("2_01_003", "no permission"),
    /* --------------------- 用户注册异常（2_01xxx） --------------------- */
    USER_NOT_EXIST("2_02_001", "user not exist"),
    USER_PASSWORD_ERROR("2_02_002", "user password error"),
    USER_NOT_ACTIVATED("2_02_003", "user not activated"),
    USER_EXIST("2_02_004", "user exist"),
    USER_NOT_EXIST_OR_PASSWORD_ERROR("2_02_005", "user not exist or password error"),

    /* ==================== 第三方服务异常（3_xxxx） ==================== */

    THIRD_PARTY_SERVICE_ERROR("3_00_001", "third party service error"),

    /* --------------------- mysql数据库异常（3_01xxx） --------------------- */
    MYSQL_DATABASE_ERROR("3_01_001", "mysql service error"),
    /* --------------------- redis数据库异常（3_02xxx） --------------------- */
    REDIS_CACHE_ERROR("3_02_001", "redis service error");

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
