package com.zeyun.common.exception;

import com.zeyun.common.result.R;
import com.zeyun.common.result.errorcode.BaseErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 适用于单体 & 微服务架构
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * 参数校验异常（@Valid / @Validated）
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public R<Void> handleMethodArgumentNotValidException(
			HttpServletRequest request,
			MethodArgumentNotValidException ex) {

		BindingResult bindingResult = ex.getBindingResult();
		FieldError fieldError = bindingResult.getFieldErrors()
				.stream()
				.findFirst()
				.orElse(null);

		String errorMsg = fieldError != null
				? fieldError.getDefaultMessage()
				: BaseErrorCode.PARAM_ERROR.getMsg();

		log.warn(
				"[PARAM_ERROR] {} {} - {}",
				request.getMethod(),
				request.getRequestURI(),
				errorMsg
		);

		return R.fail(BaseErrorCode.PARAM_ERROR, errorMsg);
	}

	/**
	 * 业务异常（Service 层主动抛出）
	 */
	@ExceptionHandler(BusinessException.class)
	public R<Void> handleBusinessException(
			HttpServletRequest request,
			BusinessException ex) {

		log.info(
				"[BUSINESS_EXCEPTION] {} {} - {} [{}]",
				request.getMethod(),
				request.getRequestURI(),
				ex.getMessage(),
				ex.getResultCode().getCode()
		);

		return R.fail(ex.getResultCode(), ex.getMessage());
	}

	/**
	 * 兜底异常（系统异常 / 未知异常）
	 */
	@ExceptionHandler(Throwable.class)
	public R<Void> handleThrowable(
			HttpServletRequest request,
			Throwable ex) {

		log.error(
				"[SYSTEM_EXCEPTION] {} {}",
				request.getMethod(),
				request.getRequestURI(),
				ex
		);

		return R.fail(BaseErrorCode.UNKNOWN_SERVER_ERROR, ex.getMessage());
	}
}
