package com.ash.common.core.domain.login;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 登录用户的菜单树
 * @author wuzw
 * @since 2025/4/17
 */
@Data
public class LoginMenuTree {
    
    /**
     * 主键
     */
    @ApiModelProperty("id")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;
    
    /**
     * 菜单名称
     */
    @ApiModelProperty("菜单名称")
    private String name;
    
    /**
     * 父id
     */
    @ApiModelProperty("父id")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long parentId;
    
    /**
     * 是否启用（0-否、1-是）
     */
    @ApiModelProperty("是否启用（0-否、1-是）")
    private Integer enabled;
}
