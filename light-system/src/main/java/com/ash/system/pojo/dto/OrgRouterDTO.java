package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 组织-负责人关联关系表 DTO对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "OrgRouterDTO对象", description = "组织-负责人关联关系表")
public class OrgRouterDTO extends BaseDTO {

    /**
     * 机构ID
     */
    @EntityField
    @ApiModelProperty("机构ID")
    private Long orgId;

    /**
     * 负责人ID=用户表ID
     */
    @EntityField
    @ApiModelProperty("负责人ID=用户表ID")
    private Long routerUserId;

}
