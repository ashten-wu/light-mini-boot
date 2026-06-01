package com.ash.common.mybatis.page;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 基础分页对象
 */
@Data
public class PageQuery {

    @ApiModelProperty(value = "当前页数（仅对分页有效）")
    private Integer curPage = 1;

    @ApiModelProperty(value = "每页数量（仅对分页有效）")
    private Integer pageSize = -1;
}
