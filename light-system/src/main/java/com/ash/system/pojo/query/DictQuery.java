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
 * 系统字典 Query对象
 */
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "DictQuery对象", description = "系统字典")
public class DictQuery extends PageQuery {

    /**
     * 字典名称
     */
    @Query(expression = ExpressionEnum.LIKE)
    @ApiModelProperty("字典名称")
    private String dictName;

    /**
     * 字典编码（唯一）
     */
    @Query(expression = ExpressionEnum.LIKE)
    @ApiModelProperty("字典编码（唯一）")
    private String dictCode;

    /**
     * 字典类型，0-列表，1-树
     */
    @Query
    @ApiModelProperty("字典类型，0-列表，1-树")
    private Integer dictType;
}
