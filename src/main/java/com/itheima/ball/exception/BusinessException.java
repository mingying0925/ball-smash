package com.itheima.ball.exception;

import com.itheima.ball.common.Constants;

/**
 * 业务异常类.
 */
public class BusinessException extends RuntimeException {

    /**
     * 错误码.
     */
    private final int code;

    /**
     * 构造函数.
     * @param message 错误消息
     */
    public BusinessException(final String message) {
        super(message);
        this.code = Constants.HTTP_BAD_REQUEST;
    }

    /**
     * 构造函数.
     * @param code 错误码
     * @param message 错误消息
     */
    public BusinessException(final int code, final String message) {
        super(message);
        this.code = code;
    }

    /**
     * 获取错误码.
     * @return 错误码
     */
    public int getCode() {
        return code;
    }
}