package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
* 角色表 DTO对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "RoleDTO对象", description = "角色表")
public class RoleDTO extends BaseDTO {

    /**
     * 角色名
     */
    @EntityField
    @ApiModelProperty("角色名")
    private String name;

    /**
     * 角色编码
     */
    @EntityField
    @ApiModelProperty("角色编码")
    private String code;

    /**
     * 是否启用（0-否、1-是）
     */
    @EntityField
    @ApiModelProperty("是否启用（0-否、1-是）")
    private Integer enabled;

    /**
     * 描述
     */
    @EntityField
    @ApiModelProperty("描述")
    private String desc;
    
    /**
     * 菜单列表
     */
    @ApiModelProperty("菜单列表")
    private List<Long> menuIds;

}
