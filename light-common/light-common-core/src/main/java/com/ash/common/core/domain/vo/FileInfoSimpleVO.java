package com.ash.common.core.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 文件简约信息
 * @author wuzw
 * @since 2025/2/8
 */
@Data
public class FileInfoSimpleVO {
    
    /**
     * 文件ID
     */
    @ApiModelProperty("文件ID")
    private Long id;
    
    /**
     * 文件名称
     */
    @ApiModelProperty("文件名称")
    private String name;
    
    /**
     * 文件地址
     */
    @ApiModelProperty("文件地址")
    private String url;
    
    /**
     * 文件类型
     */
    @ApiModelProperty("文件类型")
    private String type;
}
