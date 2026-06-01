package com.ash.system.pojo.query;

import com.ash.common.core.annotation.Query;
import com.ash.common.mybatis.page.PageQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 用户表 Query对象
* @author Create by generator at 2025/4/15
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "UserQuery对象", description = "用户表")
public class UserQuery extends PageQuery {

    /**
     * 用户名
     */
    @Query
    @ApiModelProperty("用户名")
    private String name;

    /**
     * 账号
     */
    @Query
    @ApiModelProperty("账号")
    private String account;

    /**
     * 手机号码
     */
    @Query
    @ApiModelProperty("手机号码")
    private String phone;

    /**
     * 状态：是否启用
     */
    @Query
    @ApiModelProperty("状态：是否启用")
    private Boolean enabled;

    /**
     * 用户类型（1-协管人员、2-监管单位人员、3-机构安全员、4-机构护工、5-普通用户）
     */
    @Query
    @ApiModelProperty("用户类型（1-协管人员、2-监管单位人员、3-机构安全员、4-机构护工、5-普通用户）")
    private Integer type;
}
