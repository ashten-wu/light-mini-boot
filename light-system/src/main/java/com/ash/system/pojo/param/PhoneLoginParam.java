package com.ash.system.pojo.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * 手机号码登录
 * @author wuzw
 * @since 2024/10/31
 */
@Getter
@Setter
public class PhoneLoginParam extends LoginParam {

    /**
     * 电话号码
     */
    @NotBlank(message = "手机号码不能为空")
    @ApiModelProperty("手机号码")
    private String phone;

    /**
     * 手机验证码
     */
    @NotBlank(message = "手机验证码不能为空")
    @ApiModelProperty("手机验证码")
    private String phoneCode;

}
