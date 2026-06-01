package com.ash.system.entity;

import com.ash.common.mybatis.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 文件信息表
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_file_info")
@ApiModel(value = "FileInfo对象", description = "文件信息表")
public class FileInfo extends BaseEntity {

    /**
     * 文件名
     */
    @TableField("`name`")
    private String name;

    /**
     * 文件md5
     */
    @TableField("md5")
    private String md5;

    /**
     * 文件大小（bit）
     */
    @TableField("size")
    private Long size;

    /**
     * 文件类型
     */
    @TableField("`type`")
    private String type;

    /**
     * 媒体类型
     */
    @TableField("mime_type")
    private String mimeType;

    /**
     * 文件地址
     */
    @TableField("url")
    private String url;

}
