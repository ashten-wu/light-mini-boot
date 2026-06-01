package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 角色-菜单关联表 DTO对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "RoleMenuDTO对象", description = "角色-菜单关联表")
public class RoleMenuDTO extends BaseDTO {

    /**
     * 角色ID
     */
    @EntityField
    @ApiModelProperty("角色ID")
    private Long roleId;

    /**
     * 菜单ID
     */
    @EntityField
    @ApiModelProperty("菜单ID")
    private Long menuId;

}
