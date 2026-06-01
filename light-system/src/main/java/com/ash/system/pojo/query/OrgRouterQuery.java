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
* 组织-负责人关联关系表 Query对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "OrgRouterQuery对象", description = "组织-负责人关联关系表")
public class OrgRouterQuery extends PageQuery {

    /**
     * 机构ID
     */
    @Query
    @ApiModelProperty("机构ID")
    private Long orgId;

    /**
     * 负责人ID=用户表ID
     */
    @Query
    @ApiModelProperty("负责人ID=用户表ID")
    private Long routerUserId;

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

}
