package com.ash.system.pojo.query;

import com.ash.common.core.annotation.Query;
import com.ash.common.mybatis.page.PageQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 菜单表 Query对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "MenuQuery对象", description = "菜单表")
public class MenuQuery extends PageQuery {

    /**
     * 菜单名称
     */
    @Query
    @ApiModelProperty("菜单名称")
    private String name;
    
    /**
     * 是否启用（0-否、1-是）
     */
    @Query
    @ApiModelProperty("是否启用（0-否、1-是）")
    private Integer enabled;

    /**
     * 菜单类型，1-目录，2-菜单，3-按钮c
     */
    @Query
    @ApiModelProperty("菜单类型，1-目录，2-菜单，3-按钮c")
    private Integer type;
}
