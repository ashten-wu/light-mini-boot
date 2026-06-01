package com.ash.system.pojo.param;

import com.ash.common.core.enums.LoginDeviceTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 微信登录参数
 * @author wuzw
 * @since 2025/4/9
 */
@Setter
@Getter
public class WxLoginParam {
    
    /**
     * 登录凭证
     */
    @ApiModelProperty("登录凭证")
    private String loginCode;
    
    /**
     * 手机验证码
     */
    @ApiModelProperty("手机验证码")
    private String phoneCode;
    
    /**
     * 设备类型（pc-pc端、app-app、xcx-小程序、social-第三方端
     */
    @ApiModelProperty("设备类型（pc-pc端、app-app、xcx-小程序、social-第三方端")
    private String deviceType = LoginDeviceTypeEnum.XCX.getDevice();
}
