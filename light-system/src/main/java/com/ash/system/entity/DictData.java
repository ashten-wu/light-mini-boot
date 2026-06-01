package com.ash.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ash.common.mybatis.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 系统字典数据
 */
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_dict_data")
@ApiModel(value = "DictData对象", description = "系统字典数据")
public class DictData extends BaseEntity {

    /**
     * 字典id
     */
    @TableField("dict_id")
    private Long dictId;

    /**
     * 父级id
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 字典标签
     */
    @TableField("dict_label")
    private String dictLabel;

    /**
     * 字典值
     */
    @TableField("dict_value")
    private String dictValue;

    /**
     * 回显CSS样式
     */
    @TableField("css_class")
    private String cssClass;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

}
