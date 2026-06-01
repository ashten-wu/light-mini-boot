package com.ash.common.web.aspect;

import cn.hutool.core.util.StrUtil;
import com.ash.common.web.annotation.Idempotent;
import com.ash.common.web.service.TokenService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 幂等切面
 * @author wuzw
 * @since 2026/4/7
 */
@Aspect
@Component
@Slf4j
public class IdempotentAspect {
    
    @Autowired
    private TokenService tokenService;
    
    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        // 1. 从请求头中获取 Token
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String token = attributes.getRequest().getHeader("Idempotent-Token");
        
        if (StrUtil.isBlank(token)) {
            throw new RuntimeException("缺少幂等令牌");
        }
        
        // 2. 校验 Token
        boolean isValid = tokenService.checkAndConsumeToken(idempotent.businessKey(), token);
        
        if (!isValid) {
            throw new RuntimeException("请勿重复提交");
        }
        
        // 3. 执行业务逻辑
        return joinPoint.proceed();
    }
}
