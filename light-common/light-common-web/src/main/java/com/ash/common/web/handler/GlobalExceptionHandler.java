package com.ash.common.web.handler;

import com.ash.common.core.domain.R;
import com.ash.common.core.exception.CheckCodeException;
import com.ash.common.core.exception.FrequencyLimitException;
import com.ash.common.core.exception.LimitLoginException;
import com.ash.common.core.exception.SecretKeyException;
import com.ash.common.core.exception.TipException;
import com.ash.common.core.exception.UserNotFoundException;
import com.ash.common.core.exception.WxLoginException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;

/**
 * 全局异常
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<?> validateHandler(MethodArgumentNotValidException e) {

        List<String> list = new ArrayList<>();

        e.getBindingResult().getAllErrors().forEach((error) -> {
            String errorMsg = error.getDefaultMessage();
            list.add(errorMsg);
        });

        log.error(list.toString(), e);

        return R.error(R.SUCCESS_NO_CONTENT, list.toString());
    }

    @ExceptionHandler(Exception.class)
    public R<?> defaultExceptionHandler(Exception e) {
        log.error(e.getMessage());
        return R.error(e.getMessage());
    }
    
    @ExceptionHandler(NullPointerException.class)
    public R<?> nullPointerExceptionHandler(NullPointerException e) {
        StackTraceElement[] stackTrace = e.getStackTrace();
        String msg = "空指针异常：" + stackTrace[0].getFileName() + " line：" + stackTrace[0].getLineNumber();
        log.error(msg);
        return R.error(msg);
    }

    @ExceptionHandler(FrequencyLimitException.class)
    public R<?> frequencyLimitExceptionHandler(FrequencyLimitException e) {
        log.error(e.getMessage(), e);
        return R.error(e.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public R<?> userNotFoundExceptionHandler(UserNotFoundException e) {
        log.error(e.getMessage(), e);
        return R.error(R.USER_NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(LimitLoginException.class)
    @ResponseBody
    public R<?> limitLoginExceptionHandler(LimitLoginException e) {
        log.error(e.getMessage(), e);
        return R.error(R.LIMIT_LOGIN, e.getMessage());
    }
    
    @ExceptionHandler(TipException.class)
    public R<Void> handleTipException(TipException e) {
        // 抛出异常直接返回前端信息
        return R.error(R.SUCCESS_NO_CONTENT, e.getMessage());
    }
    
    @ExceptionHandler(RuntimeException.class)
    public R<Void> runtimeExceptionHandler(RuntimeException e) {
        log.error(e.getMessage(), e);
        return R.error(R.SUCCESS_NO_CONTENT, e.getMessage());
    }
    
    @ExceptionHandler(CheckCodeException.class)
    public R<Void> checkCodeExceptionHandler(CheckCodeException e) {
        log.error(e.getMessage(), e);
        return R.error(R.SUCCESS_CODE_OUT_TIEM, e.getMessage());
    }
    
    @ExceptionHandler(SecretKeyException.class)
    public R<Void> secretKeyExceptionHandler(SecretKeyException e) {
        log.error(e.getMessage(), e);
        return R.error(R.SUCCESS_CODE_OUT_TIEM, e.getMessage());
    }
    
    @ExceptionHandler(WxLoginException.class)
    public R<Void> wxLoginExceptionHandler(WxLoginException e) {
        log.error(e.getMessage(), e);
        return R.error(e.getCode(), e.getMessage());
    }

}
