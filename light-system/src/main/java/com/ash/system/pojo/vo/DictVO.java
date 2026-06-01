package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 系统字典 VO对象
 */
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "DictVO对象", description = "系统字典")
public class DictVO extends BaseVO {

    /**
     * 字典名称
     */
    @ApiModelProperty("字典名称")
    private String dictName;

    /**
     * 字典编码（唯一）
     */
    @ApiModelProperty("字典编码（唯一）")
    private String dictCode;

    /**
     * 字典类型，0-列表，1-树
     */
    @ApiModelProperty("字典类型，0-列表，1-树")
    private Integer dictType;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    private Integer sort;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

}
