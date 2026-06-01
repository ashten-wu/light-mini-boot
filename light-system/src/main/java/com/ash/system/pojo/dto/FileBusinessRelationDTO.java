package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 文件业务关联 DTO对象
 */
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "FileBusinessRelationDTO对象", description = "文件业务关联")
public class FileBusinessRelationDTO extends BaseDTO {

    /**
     * 附件id
     */
    @EntityField
    @ApiModelProperty("附件id")
    private Long fileId;

    /**
     * 附件标识
     */
    @EntityField
    @ApiModelProperty("附件标识")
    private String attachGuid;

    /**
     * 业务标签
     */
    @EntityField
    @ApiModelProperty("业务标签")
    private String businessTag;

    /**
     * 业务id
     */
    @EntityField
    @ApiModelProperty("业务id")
    private Long businessId;

}
