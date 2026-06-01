package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 文件业务关联 VO对象
 */
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "FileBusinessRelationVO对象", description = "文件业务关联")
public class FileBusinessRelationVO extends BaseVO {

    /**
     * 附件id
     */
    @ApiModelProperty("附件id")
    private Long fileId;

    /**
     * 附件标识
     */
    @ApiModelProperty("附件标识")
    private String attachGuid;

    /**
     * 业务标签
     */
    @ApiModelProperty("业务标签")
    private String businessTag;

    /**
     * 业务id
     */
    @ApiModelProperty("业务id")
    private Long businessId;

}
