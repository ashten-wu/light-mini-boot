package com.ash.system.pojo.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Getter
@Setter
@ToString
@ApiModel(value = "UserSystemScopeBatchDTO对象", description = "用户系统权限批量保存")
public class UserSystemScopeBatchDTO {

    @ApiModelProperty("用户ID")
    @NotNull
    private Long userId;

    @ApiModelProperty("系统ID")
    @NotNull
    private Long systemId;

    @ApiModelProperty("系统编码")
    private String systemCode;

    @ApiModelProperty("资源类型")
    @NotNull
    private Integer resourceType;

    @ApiModelProperty("树节点ID列表")
    @NotEmpty
    private List<Long> resourceIds;
}
