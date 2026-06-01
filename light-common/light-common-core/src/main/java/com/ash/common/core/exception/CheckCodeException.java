package com.ash.common.core.exception;


/**
 * 校验验证码异常
 * @author wuzw
 * @since 2024/12/13
 */
public class CheckCodeException extends RuntimeException {
    
    private static final long serialVersionUID = -4150701936101185841L;
    
    public CheckCodeException() {
        super("校验验证码异常");
    }

    public CheckCodeException(String message) {
        super("校验验证码异常：" + message);
    }
}
