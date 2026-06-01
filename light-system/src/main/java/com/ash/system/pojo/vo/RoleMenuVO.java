package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
* 角色-菜单关联表 VO对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "RoleMenuVO对象", description = "角色-菜单关联表")
public class RoleMenuVO extends BaseVO {

    /**
     * 角色ID
     */
    @ApiModelProperty("角色ID")
    private Long roleId;

    /**
     * 菜单ID
     */
    @ApiModelProperty("菜单ID")
    private Long menuId;

}
