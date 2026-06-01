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
 * 文件业务关联 Query对象
 */
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "FileBusinessRelationQuery对象", description = "文件业务关联")
public class FileBusinessRelationQuery extends PageQuery {

    /**
     * 附件id
     */
    @Query
    @ApiModelProperty("附件id")
    private Long fileId;

    /**
     * 附件标识
     */
    @Query
    @ApiModelProperty("附件标识")
    private String attachGuid;

    /**
     * 业务标签
     */
    @Query
    @ApiModelProperty("业务标签")
    private String businessTag;

    /**
     * 业务id
     */
    @Query
    @ApiModelProperty("业务id")
    private Long businessId;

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
