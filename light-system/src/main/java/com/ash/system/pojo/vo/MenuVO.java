package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 菜单表 VO对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "MenuVO对象", description = "菜单表")
public class MenuVO extends BaseVO {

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
     * 图标路径
     */
    @ApiModelProperty("图标路径")
    private String icon;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    private Integer sort;

    /**
     * 路由名称
     */
    @ApiModelProperty("路由名称")
    private String routeName;

    /**
     * 菜单路径
     */
    @ApiModelProperty("菜单路径")
    private String path;

    /**
     * 是否启用（0-否、1-是）
     */
    @ApiModelProperty("是否启用（0-否、1-是）")
    private Integer enabled;

    /**
     * 组件路径
     */
    @ApiModelProperty("组件路径")
    private String component;

    /**
     * 权限字符
     */
    @ApiModelProperty("权限字符")
    private String permission;

    /**
     * 菜单类型，1-目录，2-菜单，3-按钮c
     */
    @ApiModelProperty("菜单类型，1-目录，2-菜单，3-按钮c")
    private Integer type;

    /**
     * 是否url链接（0-否、1-是）
     */
    @ApiModelProperty("是否url链接（0-否、1-是）")
    private Integer isUrl;

    /**
     * 是否缓存（0-否、1-是）
     */
    @ApiModelProperty("是否缓存（0-否、1-是）")
    private Integer isKeepAlive;

}
