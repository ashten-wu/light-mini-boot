package com.ash.system.pojo.query;

import com.ash.common.core.annotation.Query;
import com.ash.common.core.enums.ExpressionEnum;
import com.ash.common.mybatis.page.PageQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
* 组织表 Query对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "OrgQuery对象", description = "组织表")
public class OrgQuery extends PageQuery {

    /**
     * 组织名称
     */
    @Query
    @ApiModelProperty("组织名称")
    private String name;

    /**
     * 父ID
     */
    @Query
    @ApiModelProperty("父ID")
    private Long parentId;

    /**
     * 类型（1-根、2-集团职能&子公司、3-板块）
     */
    @Query
    @ApiModelProperty("类型（1-根、2-集团职能&子公司、3-板块）")
    private Integer type;

    /**
     * 序号
     */
    @Query
    @ApiModelProperty("序号")
    private Integer sort;

    /**
     * 开始日期（yyyy-MM-dd）
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Query(column = "create_time", expression = ExpressionEnum.BETWEEN)
    @ApiModelProperty("开始日期（yyyy-MM-dd）")
    private Date beginDate;

    /**
     * 结束日期（yyyy-MM-dd）
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Query(column = "create_time", expression = ExpressionEnum.BETWEEN)
    @ApiModelProperty("结束日期（yyyy-MM-dd）")
    private Date endDate;

    /**
     * 是否只查询根组织（默认为 false）
     */
    @ApiModelProperty("是否只查询根组织（默认为 false）")
    private Boolean isRoot = Boolean.FALSE;

}
