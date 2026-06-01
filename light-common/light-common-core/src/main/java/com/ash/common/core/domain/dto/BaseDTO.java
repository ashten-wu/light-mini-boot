package com.ash.common.core.domain.dto;

import com.ash.common.core.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 基础 DTO
 */
@Data
public class BaseDTO {
    
    @NotNull(message = "id不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty("id")
    private Long id;
}
