package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 用户-机构关联表 VO对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "UserOrgVO对象", description = "用户-机构关联表")
public class UserOrgVO extends BaseVO {

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 机构ID
     */
    @ApiModelProperty("机构ID")
    private Long orgId;

}
