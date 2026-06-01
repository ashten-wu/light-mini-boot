package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 用户-机构关联表 DTO对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "UserOrgDTO对象", description = "用户-机构关联表")
public class UserOrgDTO extends BaseDTO {

    /**
     * 用户ID
     */
    @EntityField
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 机构ID
     */
    @EntityField
    @ApiModelProperty("机构ID")
    private Long orgId;

}
