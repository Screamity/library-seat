package com.library.seat.common;

/**
 * 可预期的业务异常，信息直接展示给用户
 */
public class BizException extends RuntimeException {

    public BizException(String message) {
        super(message);
    }
}
