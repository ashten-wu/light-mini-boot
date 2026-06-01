package com.ash.system.mapper;

import com.ash.system.entity.Menu;
import com.ash.system.entity.RoleMenu;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* 角色-菜单关联表 Mapper接口
* @author Create by generator at 2025/4/17
*/
@Mapper
public interface RoleMenuMapper extends BaseMapper<RoleMenu> {
    
    /**
     * 获取角色的菜单信息
     * @param roleId 角色ID
     * @return
     */
    List<Menu> selectMenuByRoleId(@Param("roleId") Long roleId);
}
