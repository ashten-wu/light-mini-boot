package com.ash.system.pojo.query;

import com.ash.common.core.annotation.Query;
import com.ash.common.mybatis.page.PageQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 角色-菜单关联表 Query对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "RoleMenuQuery对象", description = "角色-菜单关联表")
public class RoleMenuQuery extends PageQuery {

    /**
     * 角色ID
     */
    @Query
    @ApiModelProperty("角色ID")
    private Long roleId;

    /**
     * 菜单ID
     */
    @Query
    @ApiModelProperty("菜单ID")
    private Long menuId;
}
