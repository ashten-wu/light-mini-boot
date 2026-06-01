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
* 系统信息表 Query对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "SystemQuery对象", description = "系统信息表")
public class SystemQuery extends PageQuery {

    /**
     * 系统编码
     */
    @Query(expression = ExpressionEnum.LIKE)
    @ApiModelProperty("系统编码")
    private String code;

    /**
     * 系统名
     */
    @Query(expression = ExpressionEnum.LIKE)
    @ApiModelProperty("系统名")
    private String name;

}
