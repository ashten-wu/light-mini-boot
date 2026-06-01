package com.ash.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ash.common.mybatis.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 用户系统资源权限表
*/
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_user_system_scope")
@ApiModel(value = "UserSystemScope对象", description = "用户系统资源权限表")
public class UserSystemScope extends BaseEntity {

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 系统id
     */
    @TableField("system_id")
    private Long systemId;

    /**
     * 系统编码
     */
    @TableField("system_code")
    private String systemCode;

    /**
     * 资源类型
     */
    @TableField("resource_type")
    private Integer resourceType;

    /**
     * 授权节点ID
     */
    @TableField("resource_id")
    private Long resourceId;

}
