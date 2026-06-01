package com.ash.system.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 菜单树
 * @author wuzw
 * @since 2025/2/10
 */
@Setter
@Getter
public class MenuTreeVO extends MenuVO {
    
    /**
     * 子菜单
     */
    @ApiModelProperty("子菜单")
    private List<MenuTreeVO> children;
}
