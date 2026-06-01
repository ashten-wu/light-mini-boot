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
* 用户-机构关联表 Query对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "UserOrgQuery对象", description = "用户-机构关联表")
public class UserOrgQuery extends PageQuery {

    /**
     * 用户ID
     */
    @Query
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 机构ID
     */
    @Query
    @ApiModelProperty("机构ID")
    private Long orgId;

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
