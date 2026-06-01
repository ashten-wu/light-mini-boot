package com.ash.system.pojo.param;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 修改密码参数
 * @author wuzw
 * @since 2025/4/9
 */
@Data
@ApiModel(value = "修改密码参数")
public class ModifyPasswordParam {
    
    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    @NotNull(message = "用户ID不能为空")
    private Long id;
    
    /**
     * 新密码
     */
    @ApiModelProperty("新密码")
    @NotBlank(message = "新密码不能为空")
    private String password;
    
    /**
     * 密码是否加密
     */
    @ApiModelProperty("密码是否加密")
    private Boolean isEncrypt = true;
    
    /**
     * 加密串唯一ID（密码为加密才必填）
     */
    @ApiModelProperty("加密串唯一ID")
    private String uuid;
}
