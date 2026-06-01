package com.ash.system.pojo.param;

import com.ash.common.core.enums.LoginDeviceTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * 前端微信扫码登录参数
 * @author wuzw
 * @since 2026/3/18
 */
@Getter
@Setter
public class WxScanLoginParam {
    
    /**
     * 微信扫码授权 code
     */
    @NotBlank(message = "微信授权code不能为空")
    @ApiModelProperty("微信扫码授权code")
    private String code;
    
    /**
     * 微信登录 state
     */
    @ApiModelProperty("登录state")
    private String state;
    
    /**
     * 设备类型，默认第三方登录端
     */
    @ApiModelProperty("设备类型，pc-pc端、app-app、xcx-小程序、social-第三方端")
    private String deviceType = LoginDeviceTypeEnum.SOCIAL.getDevice();
}
