package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 用户系统资源权限表 VO对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "UserSystemScopeVO对象", description = "用户系统资源权限表")
public class UserSystemScopeVO extends BaseVO {

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 系统id
     */
    @ApiModelProperty("系统id")
    private Long systemId;

    /**
     * 系统编码
     */
    @ApiModelProperty("系统编码")
    private String systemCode;

    /**
     * 资源类型
     */
    @ApiModelProperty("资源类型")
    private Integer resourceType;

    /**
     * 授权节点ID
     */
    @ApiModelProperty("授权节点ID")
    private Long resourceId;

}
