package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 用户-角色关联表 DTO对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "UserRoleDTO对象", description = "用户-角色关联表")
public class UserRoleDTO extends BaseDTO {

    /**
     * 用户ID
     */
    @EntityField
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 角色ID
     */
    @EntityField
    @ApiModelProperty("角色ID")
    private Long roleId;

}
