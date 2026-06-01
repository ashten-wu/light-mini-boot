package com.ash.common.web.service;

import com.ash.common.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Token 管理服务类
 * @author wuzw
 * @since 2026/4/7
 */
@Service
public class TokenService {
    
    @Autowired
    private RedisCache redisCache;
    
    // Redis key 的前缀
    private static final String TOKEN_PREFIX = "IDEMPOTENT_TOKEN:";
    
    /**
     * 生成 Token（在用户打开表单时调用）
     * @param businessKey
     * @return
     */
    public String generateToken(String businessKey) {
        String token = UUID.randomUUID().toString().replace("-", "");
        
        // redis key = 前缀 + 自定义注解业务字符串 + token
        String key = TOKEN_PREFIX + businessKey + ":" + token;
        
        // 设置过期时间，例如 5 分钟
        redisCache.set(key, "1", 5, TimeUnit.MINUTES);
        return token;
    }
    
    /**
     * 校验并删除 Token（在提交表单时调用）
     * @param businessKey 业务标识
     * @param token
     * @return
     */
    public boolean checkAndConsumeToken(String businessKey, String token) {
        // redis key = 前缀 + 自定义注解业务字符串 + token
        String key = TOKEN_PREFIX + businessKey + ":" + token;
        
        // 使用 Lua 脚本保证原子性：如果存在则删除，返回 true-1；否则返回 false-0
        String script =
                "if redis.call('exists', KEYS[1]) == 1 then " +
                        "   return redis.call('del', KEYS[1]) " +
                        "else " +
                        "   return 0 " +
                        "end";
        
        RedisScript<Long> redisScript = RedisScript.of(script, Long.class);
        Long result = redisCache.execute(redisScript, Collections.singletonList(key), null);
        
        return result != null && result == 1;
    }
}
