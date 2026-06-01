package com.ash.system.pojo.query;

import com.ash.common.core.annotation.Query;
import com.ash.common.core.enums.ExpressionEnum;
import com.ash.common.mybatis.page.PageQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 系统字典数据 Query对象
 */
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "DictDataQuery对象", description = "系统字典数据")
public class DictDataQuery extends PageQuery {

    /**
     * 字典ID
     */
    @Query
    @ApiModelProperty("字典ID")
    private Long dictId;

    /**
     * 字典标签
     */
    @Query(expression = ExpressionEnum.LIKE)
    @ApiModelProperty("字典标签")
    private String dictLabel;

    /**
     * 字典值
     */
    @Query
    @ApiModelProperty("字典值")
    private String dictValue;

}
