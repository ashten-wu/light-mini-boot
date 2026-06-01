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
* 用户系统资源权限表 Query对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "UserSystemScopeQuery对象", description = "用户系统资源权限表")
public class UserSystemScopeQuery extends PageQuery {

    /**
     * 用户ID
     */
    @Query
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 系统id
     */
    @Query
    @ApiModelProperty("系统id")
    private Long systemId;

    /**
     * 授权节点ID
     */
    @Query
    @ApiModelProperty("授权节点ID")
    private Long resourceId;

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
