package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 用户系统资源权限表 DTO对象
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "UserSystemScopeDTO对象", description = "用户系统资源权限表")
public class UserSystemScopeDTO extends BaseDTO {

    /**
     * 用户ID
     */
    @EntityField
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 系统id
     */
    @EntityField
    @ApiModelProperty("系统id")
    private Long systemId;

    /**
     * 系统编码
     */
    @EntityField
    @ApiModelProperty("系统编码")
    private String systemCode;

    /**
     * 资源类型
     */
    @EntityField
    @ApiModelProperty("资源类型")
    private Integer resourceType;

    /**
     * 授权节点ID
     */
    @EntityField
    @ApiModelProperty("授权节点ID")
    private Long resourceId;

}
