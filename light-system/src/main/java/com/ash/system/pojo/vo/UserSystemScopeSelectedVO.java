package com.ash.system.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@ApiModel(value = "UserSystemScopeSelectedVO对象", description = "已选中的权限节点")
public class UserSystemScopeSelectedVO {

    @ApiModelProperty("记录ID")
    private Long id;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("系统ID")
    private Long systemId;

    @ApiModelProperty("系统编码")
    private String systemCode;

    @ApiModelProperty("资源类型")
    private Integer resourceType;

    @ApiModelProperty("资源ID")
    private Long resourceId;
}
