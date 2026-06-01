package com.ash.common.satoken.handler;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import com.ash.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * SaToken异常处理类
 * @author wuzw
 * @since 2025/4/9
 */
@RestControllerAdvice
@Slf4j
public class SatokenExceptionHandler {
    
    @ExceptionHandler(NotLoginException.class)
    public R<?> notLoginExceptionHandler(NotLoginException e) {
        log.error(e.getMessage(), e);
        return R.error(R.UNAUTHORIZED, e.getMessage());
    }
    
    @ExceptionHandler(NotPermissionException.class)
    public R<?> notPermissionExceptionHandler(NotPermissionException e) {
        log.error(e.getMessage(), e);
        return R.error(R.NO_PERMISSION, e.getMessage());
    }
}
