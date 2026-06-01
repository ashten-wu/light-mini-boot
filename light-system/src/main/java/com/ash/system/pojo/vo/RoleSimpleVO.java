package com.ash.system.pojo.vo;

import com.ash.common.core.domain.login.RoleShort;
import com.ash.system.entity.Menu;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 角色简单对象
 * @author wuzw
 * @since 2025/2/12
 */
@Setter
@Getter
public class RoleSimpleVO extends RoleShort {
    
    /**
     * 菜单列表
     */
    @ApiModelProperty("菜单列表")
    private List<Menu> menus;
}
