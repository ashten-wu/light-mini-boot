package com.ash.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 登录设备类型
 * @author Create by whz at 2024/2/1
 */
@Getter
@AllArgsConstructor
public enum LoginDeviceTypeEnum {
    /**
     * pc端
     */
    PC("pc"),
    
    /**
     * app端
     */
    APP("app"),
    
    /**
     * 小程序端
     */
    XCX("xcx"),
    
    /**
     * social第三方端
     */
    SOCIAL("social");
    
    private final String device;
}
