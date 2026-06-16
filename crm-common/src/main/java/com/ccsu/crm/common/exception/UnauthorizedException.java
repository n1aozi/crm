package com.ccsu.crm.common.exception;

/**
 * @author hellowolrd  2026/06/16 10:30
 * @description: 认证失败异常（401）
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
