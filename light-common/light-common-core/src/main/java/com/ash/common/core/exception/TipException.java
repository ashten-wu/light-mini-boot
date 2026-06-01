package com.ash.common.core.exception;

/**
 * 一些输出信息而不是直接报错
 * @author wuzw
 * @since 2025/4/11
 */
public class TipException extends RuntimeException {
    
    private static final long serialVersionUID = -5564071122218502632L;
    
    public TipException(String msg) {
        super(msg);
    }
}
