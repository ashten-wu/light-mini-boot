package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
* 组织表 DTO对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "OrgDTO对象", description = "组织表")
public class OrgDTO extends BaseDTO {

    /**
     * 组织名称
     */
    @EntityField
    @ApiModelProperty("组织名称")
    private String name;

    /**
     * 父ID
     */
    @EntityField
    @ApiModelProperty("父ID")
    private Long parentId;

    /**
     * 类型（1-根、2-集团职能&子公司、3-板块）
     */
    @EntityField
    @ApiModelProperty("类型（1-根、2-集团职能&子公司、3-板块）")
    private Integer type;

    /**
     * 序号
     */
    @EntityField
    @ApiModelProperty("序号")
    private Integer sort;

    /**
     * 部门负责人ID集合
     */
    @ApiModelProperty("部门负责人ID集合")
    private List<Long> routerUserIds;

}
