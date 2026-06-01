package com.ash.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ash.common.mybatis.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 组织-负责人关联关系表
*/
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_org_router")
@ApiModel(value = "OrgRouter对象", description = "组织-负责人关联关系表")
public class OrgRouter extends BaseEntity {

    /**
     * 机构ID
     */
    @TableField("org_id")
    private Long orgId;

    /**
     * 负责人ID=用户表ID
     */
    @TableField("router_user_id")
    private Long routerUserId;

}
