package com.ash.system.pojo.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * 账号登录信息
 * @author wuzw
 * @since 2024/10/31
 */
@Getter
@Setter
public class AccountLoginParam extends LoginParam {

    /**
     * 账号
     */
    @NotBlank(message = "账号不能为空")
    @ApiModelProperty("账号")
    private String account;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @ApiModelProperty("密码")
    private String password;

    /**
     * 密码是否加密
     */
    @ApiModelProperty("密码是否加密")
    private Boolean isEncrypt = true;
}
