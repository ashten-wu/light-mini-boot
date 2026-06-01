package com.ash.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ash.common.mybatis.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 文件业务关联
 */
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_file_business_relation")
@ApiModel(value = "FileBusinessRelation对象", description = "文件业务关联")
public class FileBusinessRelation extends BaseEntity {

    /**
     * 附件id
     */
    @TableField("file_id")
    private Long fileId;

    /**
     * 附件标识
     */
    @TableField("attach_guid")
    private String attachGuid;

    /**
     * 业务标签
     */
    @TableField("business_tag")
    private String businessTag;

    /**
     * 业务id
     */
    @TableField("business_id")
    private Long businessId;

}
