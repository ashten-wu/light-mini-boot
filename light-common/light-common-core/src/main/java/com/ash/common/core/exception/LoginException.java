package com.ash.common.core.exception;

/**
 * 登录异常
 * @author wuzw
 * @since 2025/2/7
 */
public class LoginException extends RuntimeException{
    
    private static final long serialVersionUID = -3559560798038062112L;
    
    public LoginException() {
        super("登录失败");
    }
    
    public LoginException(String message) {
        super("登录失败：" + message);
    }
}
