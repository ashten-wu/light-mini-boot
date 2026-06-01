package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 系统信息表 VO对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "SystemVO对象", description = "系统信息表")
public class SystemVO extends BaseVO {

    /**
     * 系统编码
     */
    @ApiModelProperty("系统编码")
    private String code;

    /**
     * 系统名
     */
    @ApiModelProperty("系统名")
    private String name;

    /**
     * 序号
     */
    @ApiModelProperty("序号")
    private Integer sort;

}
