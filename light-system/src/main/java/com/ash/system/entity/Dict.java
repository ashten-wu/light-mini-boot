package com.ash.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ash.common.mybatis.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 系统字典
 */
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_dict")
@ApiModel(value = "Dict对象", description = "系统字典")
public class Dict extends BaseEntity {

    /**
     * 字典名称
     */
    @TableField("dict_name")
    private String dictName;

    /**
     * 字典编码（唯一）
     */
    @TableField("dict_code")
    private String dictCode;

    /**
     * 字典类型，0-列表，1-树
     */
    @TableField("dict_type")
    private Integer dictType;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

}
