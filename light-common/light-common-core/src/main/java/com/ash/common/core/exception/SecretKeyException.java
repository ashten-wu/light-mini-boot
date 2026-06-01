package com.ash.common.core.exception;

/**
 * 密钥相关异常
 * @author wuzw
 * @since 2024/12/27
 */
public class SecretKeyException extends RuntimeException {
    private static final long serialVersionUID = -6135299553848139108L;
    
    public SecretKeyException() {
        super("密钥异常");
    }

    public SecretKeyException(String message) {
        super(message);
    }
}
