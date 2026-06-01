package com.ash.system.pojo.param;

import com.ash.common.core.enums.LoginDeviceTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 登录参数
 * @author wuzw
 * @since 2024/10/31
 */
@Data
public class LoginParam {

    /**
     * 唯一ID
     */
    @ApiModelProperty("唯一ID")
    private String uuid;

    /**
     * 验证码
     */
    @ApiModelProperty("验证码")
    private String code;

    /**
     * 是否校验验证码，默认为 false
     */
    @ApiModelProperty("是否校验验证码，默认为 false")
    private Boolean isCheckCode = false;

    /**
     * 设备类型（pc-pc端、app-app、xcx-小程序、social-第三方端
     */
    @ApiModelProperty("设备类型（pc-pc端、app-app、xcx-小程序、social-第三方端")
    private String deviceType = LoginDeviceTypeEnum.PC.getDevice();
}
