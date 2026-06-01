package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 系统信息表 DTO对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "SystemDTO对象", description = "系统信息表")
public class SystemDTO extends BaseDTO {

    /**
     * 系统编码
     */
    @EntityField
    @ApiModelProperty("系统编码")
    private String code;

    /**
     * 系统名
     */
    @EntityField
    @ApiModelProperty("系统名")
    private String name;

    /**
     * 序号
     */
    @EntityField
    @ApiModelProperty("序号")
    private Integer sort;

}
