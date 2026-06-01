package com.ash.system.pojo.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 注册参数
 * @author wuzw
 * @since 2024/11/7
 */
@Data
public class RegisterParam {
    
    /**
     * 账号
     */
    @ApiModelProperty("账号")
    private String account;
    
    /**
     * 密码
     */
    @ApiModelProperty("密码")
    private String password;
    
    /**
     * 手机号码
     */
    @ApiModelProperty("手机号码")
    private String phone;
    
    /**
     * 验证码
     */
    @ApiModelProperty("验证码")
    private String code;
}
