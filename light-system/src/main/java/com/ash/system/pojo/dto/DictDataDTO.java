package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 系统字典数据 DTO对象
 */
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "DictDataDTO对象", description = "系统字典数据")
public class DictDataDTO extends BaseDTO {

    /**
     * 字典id
     */
    @EntityField
    @ApiModelProperty("字典id")
    private Long dictId;

    /**
     * 父级id
     */
    @EntityField
    @ApiModelProperty("父级id")
    private Long parentId;

    /**
     * 字典标签
     */
    @EntityField
    @ApiModelProperty("字典标签")
    private String dictLabel;

    /**
     * 字典值
     */
    @EntityField
    @ApiModelProperty("字典值")
    private String dictValue;

    /**
     * 回显CSS样式
     */
    @EntityField
    @ApiModelProperty("回显CSS样式")
    private String cssClass;

    /**
     * 备注
     */
    @EntityField
    @ApiModelProperty("备注")
    private String remark;

    /**
     * 排序
     */
    @EntityField
    @ApiModelProperty("排序")
    private Integer sort;

}
