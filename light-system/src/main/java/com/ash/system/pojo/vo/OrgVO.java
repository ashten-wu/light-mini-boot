package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
* 组织表 VO对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "OrgVO对象", description = "组织表")
public class OrgVO extends BaseVO {

    /**
     * 组织名称
     */
    @ApiModelProperty("组织名称")
    private String name;

    /**
     * 父ID
     */
    @ApiModelProperty("父ID")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long parentId;

    /**
     * 层级路径
     */
    @ApiModelProperty("层级路径")
    private String path;

    /**
     * 类型（1-根、2-集团职能&子公司、3-板块）
     */
    @ApiModelProperty("类型（1-根、2-集团职能&子公司、3-板块）")
    private Integer type;

    /**
     * 序号
     */
    @ApiModelProperty("序号")
    private Integer sort;

    /**
     * 人员数
     */
    @ApiModelProperty("人员数")
    private Long userCount;

    /**
     * 部门负责人ID集合
     */
    @ApiModelProperty("部门负责人ID集合")
    private List<UserVO> routerUsers;

    /**
     * 子组织列表
     */
    @ApiModelProperty("子组织列表")
    private List<OrgVO> children;

}
