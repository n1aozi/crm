package com.ccsu.crm.common.exception;

/**
 * @author hellowolrd  2026/06/16 10:30
 * @description: 权限不足异常（403）
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }

    public ForbiddenException(String message, Throwable cause) {
        super(message, cause);
    }
}
