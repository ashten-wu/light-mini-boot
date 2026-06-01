package com.ash.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ash.common.mybatis.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 用户-机构关联表
*/
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_user_org")
@ApiModel(value = "UserOrg对象", description = "用户-机构关联表")
public class UserOrg extends BaseEntity {

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 机构ID
     */
    @TableField("org_id")
    private Long orgId;

}
