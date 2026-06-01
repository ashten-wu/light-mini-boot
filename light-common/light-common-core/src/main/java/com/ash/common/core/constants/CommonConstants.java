package com.ash.common.core.constants;

/**
 * @author Create by whz at 2024/1/3
 */
public class CommonConstants {

    /**
     * 缓存LOGIN_UUID的key模板
     */
    public static final String TOKEN_CACHE_KEY = "TOKEN:{}";

    /**
     * 缓存USER的key模板
     */
    public static final String USER_CACHE_KEY = "USER:{}";

    /**
     * 登录验证码缓存key模版
     */
    public static final String LOGIN_CODE_CACHE_FORMAT = "login:code:{}";
    
    /**
     * 密码加密的公钥私钥存储 key 模板
     */
    public static final String LOGIN_PS_ENCRYPT_KEY = "login:encrypt:{}";
    
    /**
     * 公钥的 key
     */
    public static final String PUBLIC_KEY = "publicKey";
    
    /**
     * 私钥的 key
     */
    public static final String PRIVATE_KEY = "privateKey";

}
