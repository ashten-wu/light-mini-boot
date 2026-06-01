package com.ash.system.entity;

import com.ash.common.mybatis.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 角色表
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_role")
@ApiModel(value = "Role对象", description = "角色表")
public class Role extends BaseEntity {

    /**
     * 角色名
     */
    @TableField("`name`")
    private String name;

    /**
     * 角色编码
     */
    @TableField("`code`")
    private String code;

    /**
     * 是否启用（0-否、1-是）
     */
    @TableField("enabled")
    private Integer enabled;

    /**
     * 描述
     */
    @TableField("`desc`")
    private String desc;

}
