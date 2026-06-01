package com.ash.system.pojo.query;

import com.ash.common.core.annotation.Query;
import com.ash.common.mybatis.page.PageQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 文件信息表 Query对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "FileInfoQuery对象", description = "文件信息表")
public class FileInfoQuery extends PageQuery {

    /**
     * 文件名
     */
    @Query
    @ApiModelProperty("文件名")
    private String name;

    /**
     * 文件类型
     */
    @Query
    @ApiModelProperty("文件类型")
    private String type;
}
