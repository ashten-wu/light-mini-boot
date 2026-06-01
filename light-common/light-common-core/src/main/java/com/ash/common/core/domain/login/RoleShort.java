package com.ash.common.core.domain.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 角色简短信息
 * @author wuzw
 * @since 2025/2/13
 */
@Data
public class RoleShort {
    
    /**
     * 角色ID
     */
    @ApiModelProperty("角色ID")
    private Long id;
    
    /**
     * 角色名称
     */
    @ApiModelProperty("角色名称")
    private String name;
    
    /**
     * 角色编码
     */
    @ApiModelProperty("角色编码")
    private String code;
}
