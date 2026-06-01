package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 组织-负责人关联关系表 VO对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "OrgRouterVO对象", description = "组织-负责人关联关系表")
public class OrgRouterVO extends BaseVO {

    /**
     * 机构ID
     */
    @ApiModelProperty("机构ID")
    private Long orgId;

    /**
     * 负责人ID=用户表ID
     */
    @ApiModelProperty("负责人ID=用户表ID")
    private Long routerUserId;

}
