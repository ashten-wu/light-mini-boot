package com.ash.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ash.common.mybatis.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 系统信息表
*/
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_system")
@ApiModel(value = "System对象", description = "系统信息表")
public class System extends BaseEntity {

    /**
     * 系统编码
     */
    @TableField("`code`")
    private String code;

    /**
     * 系统名
     */
    @TableField("`name`")
    private String name;

    /**
     * 序号
     */
    @TableField("sort")
    private Integer sort;

}
