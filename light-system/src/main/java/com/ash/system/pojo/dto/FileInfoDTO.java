package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
* 文件信息表 DTO对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "FileInfoDTO对象", description = "文件信息表")
public class FileInfoDTO extends BaseDTO {

    /**
     * 文件名
     */
    @EntityField
    @ApiModelProperty("文件名")
    private String name;

    /**
     * 文件md5
     */
    @EntityField
    @ApiModelProperty("文件md5")
    private String md5;

    /**
     * 文件大小（bit）
     */
    @EntityField
    @ApiModelProperty("文件大小（bit）")
    private Long size;

    /**
     * 文件类型
     */
    @EntityField
    @ApiModelProperty("文件类型")
    private String type;

    /**
     * 媒体类型
     */
    @EntityField
    @ApiModelProperty("媒体类型")
    private String mimeType;

    /**
     * 文件地址
     */
    @EntityField
    @ApiModelProperty("文件地址")
    private String url;

}
