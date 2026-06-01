package com.ash.common.core.domain.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 登录对象的角色对象
 * @author wuzw
 * @since 2025/2/13
 */
@Data
public class LoginRole {
    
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
    
    /**
     * 权限字符
     */
    @ApiModelProperty("权限字符")
    private List<String> permissions;
    
    /**
     * 菜单树
     */
    @ApiModelProperty("菜单树")
    private List<LoginMenuTree> menus;
}
