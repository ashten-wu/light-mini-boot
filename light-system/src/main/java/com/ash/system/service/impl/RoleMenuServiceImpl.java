package com.ash.system.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.ash.system.entity.RoleMenu;
import com.ash.system.pojo.dto.RoleMenuDTO;
import com.ash.system.pojo.query.RoleMenuQuery;
import com.ash.system.pojo.vo.RoleMenuVO;
import com.ash.system.mapper.RoleMenuMapper;
import com.ash.system.service.RoleMenuService;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
* 角色-菜单关联表 服务实现类
* @author Create by generator at 2025/4/17
*/
@Service
public class RoleMenuServiceImpl extends BaseServiceImpl<RoleMenuMapper, RoleMenu, RoleMenuDTO, RoleMenuVO, RoleMenuQuery> implements RoleMenuService {
    
    @Autowired
    private RoleMenuMapper roleMenuMapper;
    
    @Override
    public void addRelationForRole(Long roleId, List<Long> menuIds) {
        if(CollectionUtil.isNotEmpty(menuIds)) {
            // 构建角色菜单关联关系
            List<RoleMenu> roleMenus = menuIds.stream().map(m -> {
                RoleMenu roleMenu = new RoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(m);
                return roleMenu;
            }).collect(Collectors.toList());
            
            if(CollectionUtil.isNotEmpty(roleMenus)) {
                this.saveBatch(roleMenus); // 批量插入
            }
        }
    }
    
    @Override
    public void deleteByRoleId(Long roleId) {
        LambdaQueryWrapper<RoleMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RoleMenu::getRoleId, roleId);
        remove(queryWrapper);
    }
    
    @Override
    public void deleteByMenuId(Long menuId) {
        LambdaQueryWrapper<RoleMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RoleMenu::getMenuId, menuId);
        remove(queryWrapper);
    }
    
    @Override
    public void deleteByRoleId(Long roleId, List<Long> menuIds) {
        if(CollectionUtil.isNotEmpty(menuIds)) {
            // 删除角色菜单
            LambdaQueryWrapper<RoleMenu> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(RoleMenu::getRoleId, roleId)
                    .in(RoleMenu::getMenuId, menuIds);
            remove(queryWrapper);
        }
    }
    
    @Override
    public void updateForRole(Long roleId, List<Long> menuIds) {
        List<Long> oldMenuIds = listMenuIdsByRoleId(roleId); // 之前的菜单ID
        HashSet<Long> oldMenuIdsSet = new HashSet<>();
        if(CollectionUtil.isNotEmpty(oldMenuIds)) {
            oldMenuIdsSet.addAll(oldMenuIds);
        }
        
        HashSet<Long> newMenuIdsSet = new HashSet<>();
        if(CollectionUtil.isNotEmpty(menuIds)) {
            newMenuIdsSet.addAll(menuIds);
        }
        
        // 找到要删除的菜单ID
        if(CollectionUtil.isNotEmpty(oldMenuIdsSet)) {
            HashSet<Long> delteMenuIds = new HashSet<>(oldMenuIdsSet);
            delteMenuIds.removeAll(newMenuIdsSet);
            
            // 删除
            deleteByRoleId(roleId, new ArrayList<>(delteMenuIds));
        }
        
        // 找到要新增的菜单ID
        if(CollectionUtil.isNotEmpty(newMenuIdsSet)) {
            HashSet<Long> addMenuIds = new HashSet<>(newMenuIdsSet);
            addMenuIds.removeAll(oldMenuIdsSet);
            
            // 新增
            addRelationForRole(roleId, new ArrayList<>(addMenuIds));
        }
    }
    
    @Override
    public List<Long> listMenuIdsByRoleId(Long roleId) {
        // 查询角色的所有菜单关联关系
        LambdaQueryWrapper<RoleMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RoleMenu::getRoleId, roleId);
        List<RoleMenu> list = list(queryWrapper);
        
        // 收集菜单ID
        List<Long> menuIds = list.stream().map(RoleMenu::getMenuId).distinct().collect(Collectors.toList());
        return menuIds;
    }
}
