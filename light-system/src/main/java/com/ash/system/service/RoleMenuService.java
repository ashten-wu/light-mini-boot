package com.ash.system.service;

import com.ash.system.entity.RoleMenu;
import com.ash.common.mybatis.service.BaseService;
import com.ash.system.pojo.dto.RoleMenuDTO;
import com.ash.system.pojo.query.RoleMenuQuery;
import com.ash.system.pojo.vo.RoleMenuVO;

import java.util.List;

/**
* 角色-菜单关联表 服务类
* @author Create by generator at 2025/4/17
*/
public interface RoleMenuService extends BaseService<RoleMenu, RoleMenuDTO, RoleMenuVO, RoleMenuQuery> {
    
     /* 给某个角色添加菜单关联关系
     * @param roleId 角色ID
     * @param menuIds 菜单ID集合
     */
    public void addRelationForRole(Long roleId, List<Long> menuIds);
    
    /**
     * 删除角色所有的菜单关联关系
     * @param roleId 角色ID
     */
    public void deleteByRoleId(Long roleId);
    
    /**
     * 删除菜单的所有角色关联关系
     * @param menuId 菜单ID
     */
    public void deleteByMenuId(Long menuId);
    
    /**
     * 删除角色某些菜单关联关系
     * @param roleId 角色ID
     * @param menuIds 要删除的菜单ID
     */
    public void deleteByRoleId(Long roleId, List<Long> menuIds);
    
    /**
     * 更新角色的菜单关联关系
     * @param roleId
     * @param menuIds
     */
    public void updateForRole(Long roleId, List<Long> menuIds);
    
    /**
     * 获取角色关联的菜单ID
     * @param roleId 角色ID
     * @return
     */
    public List<Long> listMenuIdsByRoleId(Long roleId);
}
