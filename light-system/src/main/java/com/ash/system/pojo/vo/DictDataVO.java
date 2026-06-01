package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 系统字典数据 VO对象
 */
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "DictDataVO对象", description = "系统字典数据")
public class DictDataVO extends BaseVO {

    /**
     * 字典id
     */
    @ApiModelProperty("字典id")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long dictId;

    /**
     * 父级id
     */
    @ApiModelProperty("父级id")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long parentId;

    /**
     * 字典标签
     */
    @ApiModelProperty("字典标签")
    private String dictLabel;

    /**
     * 字典值
     */
    @ApiModelProperty("字典值")
    private String dictValue;

    /**
     * 回显CSS样式
     */
    @ApiModelProperty("回显CSS样式")
    private String cssClass;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    private Integer sort;

}
