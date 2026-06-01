package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 系统字典 DTO对象
 */
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "DictDTO对象", description = "系统字典")
public class DictDTO extends BaseDTO {

    /**
     * 字典名称
     */
    @EntityField
    @ApiModelProperty("字典名称")
    private String dictName;

    /**
     * 字典编码（唯一）
     */
    @EntityField
    @ApiModelProperty("字典编码（唯一）")
    private String dictCode;

    /**
     * 字典类型，0-列表，1-树
     */
    @EntityField
    @ApiModelProperty("字典类型，0-列表，1-树")
    private Integer dictType;

    /**
     * 排序
     */
    @EntityField
    @ApiModelProperty("排序")
    private Integer sort;

    /**
     * 备注
     */
    @EntityField
    @ApiModelProperty("备注")
    private String remark;

}
