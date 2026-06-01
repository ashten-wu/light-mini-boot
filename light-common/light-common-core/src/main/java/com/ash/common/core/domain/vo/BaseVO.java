package com.ash.common.core.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 基础VO
 */
@Data
public class BaseVO {
    
    /**
     * 主键
     */
    @ApiModelProperty("id")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;
    
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createTime;
    
    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long createBy;
    
    /**
     * 修改时间
     */
    @ApiModelProperty("更新时间")
    private Date updateTime;
    
    /**
     * 修改人
     */
    @ApiModelProperty("修改人")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long updateBy;
}
