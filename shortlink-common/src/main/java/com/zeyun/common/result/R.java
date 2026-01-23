package com.zeyun.common.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.zeyun.common.result.errorcode.BaseErrorCode;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 通用接口返回对象
 *
 * @param <T> 返回数据类型
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class R<T> implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	/**
	 * 业务状态码（来源于 BaseErrorCode）
	 */
	private String code;

	/**
	 * 返回消息（来源于 BaseErrorCode）
	 */
	private String msg;

	/**
	 * 返回数据
	 */
	private T data;

	/**
	 * 私有构造，禁止外部 new
	 */
	private R(BaseErrorCode baseErrorCode, T data) {
		this.code = baseErrorCode.getCode();
		this.msg = baseErrorCode.getMsg();
		this.data = data;
	}

	/* ==================== 成功返回 ==================== */

	public static <T> R<T> success() {
		return new R<>(BaseErrorCode.SUCCESS, null);
	}

	public static <T> R<T> success(T data) {
		return new R<>(BaseErrorCode.SUCCESS, data);
	}

	public static <T> R<T> success(BaseErrorCode baseErrorCode) {
		return new R<>(baseErrorCode, null);
	}

	/* ==================== 失败返回 ==================== */

	public static <T> R<T> fail(BaseErrorCode baseErrorCode) {
		return new R<>(baseErrorCode, null);
	}

	public static <T> R<T> fail(BaseErrorCode baseErrorCode, String msg) {
		R<T> r = new R<>(baseErrorCode, null);
		r.setMsg(msg);
		return r;
	}
}
