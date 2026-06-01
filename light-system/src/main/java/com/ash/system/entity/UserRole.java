package com.ash.system.entity;

import com.ash.common.mybatis.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 用户-角色关联表
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_user_role")
@ApiModel(value = "UserRole对象", description = "用户-角色关联表")
public class UserRole extends BaseEntity {

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 角色ID
     */
    @TableField("role_id")
    private Long roleId;

}
