package com.ash.system.pojo.query;

import com.ash.common.core.annotation.Query;
import com.ash.common.mybatis.page.PageQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 用户-角色关联表 Query对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "UserRoleQuery对象", description = "用户-角色关联表")
public class UserRoleQuery extends PageQuery {

    /**
     * 用户ID
     */
    @Query
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 角色ID
     */
    @Query
    @ApiModelProperty("角色ID")
    private Long roleId;
}
