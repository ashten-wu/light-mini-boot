package com.ash.system.entity;

import com.ash.common.mybatis.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 菜单表
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_menu")
@ApiModel(value = "Menu对象", description = "菜单表")
public class Menu extends BaseEntity {

    /**
     * 菜单名称
     */
    @TableField("`name`")
    private String name;

    /**
     * 父id
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 图标路径
     */
    @TableField("icon")
    private String icon;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 路由名称
     */
    @TableField("route_name")
    private String routeName;

    /**
     * 菜单路径
     */
    @TableField("`path`")
    private String path;

    /**
     * 是否启用（0-否、1-是）
     */
    @TableField("enabled")
    private Integer enabled;

    /**
     * 组件路径
     */
    @TableField("`component`")
    private String component;

    /**
     * 权限字符
     */
    @TableField("permission")
    private String permission;

    /**
     * 菜单类型，1-目录，2-菜单，3-按钮c
     */
    @TableField("`type`")
    private Integer type;

    /**
     * 是否url链接（0-否、1-是）
     */
    @TableField("is_url")
    private Integer isUrl;

    /**
     * 是否缓存（0-否、1-是）
     */
    @TableField("is_keep_alive")
    private Integer isKeepAlive;

}
