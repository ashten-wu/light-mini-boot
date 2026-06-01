package com.ash.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ash.common.mybatis.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 组织表
*/
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_org")
@ApiModel(value = "Org对象", description = "组织表")
public class Org extends BaseEntity {

    /**
     * 组织名称
     */
    @TableField("`name`")
    private String name;

    /**
     * 父ID
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 层级路径
     */
    @TableField("`path`")
    private String path;

    /**
     * 类型（1-根、2-集团职能&子公司、3-板块）
     */
    @TableField("`type`")
    private Integer type;

    /**
     * 序号
     */
    @TableField("sort")
    private Integer sort;

}
