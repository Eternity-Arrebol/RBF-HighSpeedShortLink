package com.zeyun.common.exception;

import com.zeyun.common.result.errorcode.BaseErrorCode;
import lombok.Getter;

/**
 * 业务异常（可预期）
 */
@Getter
public class ServiceException extends RuntimeException {

    private final BaseErrorCode resultCode;

    public ServiceException(BaseErrorCode resultCode) {
        super(resultCode.getMsg());
        this.resultCode = resultCode;
    }

    public ServiceException(BaseErrorCode resultCode, String detailMessage) {
        super(detailMessage);
        this.resultCode = resultCode;
    }
}
