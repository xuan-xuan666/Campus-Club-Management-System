package com.work1.backend.common;

import lombok.Getter;

/**
 * 业务异常。抛出后由 GlobalExceptionHandler 统一转成 R。
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(ResultCode.BIZ_ERROR.getCode(), message);
    }

    public BizException(ResultCode resultCode) {
        this(resultCode.getCode(), resultCode.getMessage());
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}
