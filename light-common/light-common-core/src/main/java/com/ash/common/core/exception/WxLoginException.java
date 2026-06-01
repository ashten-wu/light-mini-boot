package com.ash.common.core.exception;

/**
 * 微信登录异常类
 * @author wuzw
 * @since 2025/4/9
 */
public class WxLoginException extends RuntimeException {
    
    private static final long serialVersionUID = 3587277245737426468L;
    
    private Integer code = 201;
    
    public WxLoginException(String message) {
        super(message);
    }
    
    public WxLoginException(String message, Integer code) {
        super(message);
        this.code = code;
    }
    
    /**
     * 获取错误码
     * @return
     */
    public Integer getCode() {
        return code;
    }
}
