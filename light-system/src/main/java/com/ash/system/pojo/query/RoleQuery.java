package com.ash.system.pojo.query;

import com.ash.common.core.annotation.Query;
import com.ash.common.mybatis.page.PageQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 角色表 Query对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "RoleQuery对象", description = "角色表")
public class RoleQuery extends PageQuery {

    /**
     * 角色名
     */
    @Query
    @ApiModelProperty("角色名")
    private String name;

    /**
     * 角色编码
     */
    @Query
    @ApiModelProperty("角色编码")
    private String code;

    /**
     * 是否启用（0-否、1-是）
     */
    @Query
    @ApiModelProperty("是否启用（0-否、1-是）")
    private Integer enabled;

}
