package com.zeyun.common.exception;

import com.zeyun.common.result.errorcode.BaseErrorCode;
import lombok.Getter;

/**
 * 业务异常（可预期）
 */
@Getter
public class BusinessException extends RuntimeException {

    private final BaseErrorCode resultCode;

    public BusinessException(BaseErrorCode resultCode) {
        super(resultCode.getMsg());
        this.resultCode = resultCode;
    }

    public BusinessException(BaseErrorCode resultCode, String detailMessage) {
        super(detailMessage);
        this.resultCode = resultCode;
    }
}
