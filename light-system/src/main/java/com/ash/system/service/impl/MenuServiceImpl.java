package com.ash.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.ash.common.core.enums.YesOrNoEnum;
import com.ash.system.entity.Menu;
import com.ash.system.pojo.dto.MenuDTO;
import com.ash.system.pojo.query.MenuQuery;
import com.ash.system.pojo.vo.MenuTreeVO;
import com.ash.system.pojo.vo.MenuVO;
import com.ash.system.mapper.MenuMapper;
import com.ash.system.service.MenuService;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.ash.system.service.RoleMenuService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* 菜单表 服务实现类
* @author Create by generator at 2025/4/17
*/
@Service
public class MenuServiceImpl extends BaseServiceImpl<MenuMapper, Menu, MenuDTO, MenuVO, MenuQuery> implements MenuService {
    
    @Autowired
    private RoleMenuService roleMenuService;
    
    /**
     * 根菜单id
     */
    private final Long ROOT_MENU_ID = 1L;
    
    /**
     * 新增前处理
     * @param dto 传输对象
     * @return
     */
    @Override
    public MenuDTO beforeAddHandler(MenuDTO dto) {
        Integer enabled = dto.getEnabled();
        if(enabled == null) {
            dto.setEnabled(YesOrNoEnum.YES.getValue()); // 默认启用
        }
        
        Long parentId = dto.getParentId();
        if(parentId == null) {
            dto.setParentId(ROOT_MENU_ID);
        }
        
        String permission = dto.getPermission();
        if(StrUtil.isNotBlank(permission)) {
            if(this.isExistByPermission(permission)) {
                throw new RuntimeException("权限字符已存在，请重新填写");
            }
        }
        
        return dto;
    }
    
    /**
     * 删除菜单
     * @param id
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        this.removeById(id);
        
        // 删除角色-菜单关联关系
        roleMenuService.deleteByMenuId(id);
        
        // 删除子菜单
        List<Menu> childMenus = getChildren(id);
        if(CollectionUtil.isNotEmpty(childMenus)) {
            childMenus.forEach(childMenu -> {
                deleteById(childMenu.getId());
            });
        }
    }
    
    /**
     * 获取子菜单
     * @param menuId
     * @return
     */
    private List<Menu> getChildren(Long menuId) {
        LambdaQueryWrapper<Menu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Menu::getParentId, menuId);
        return list(queryWrapper);
    }
    
    /**
     * 查询条件
     * @param query 查询参数
     * @return
     */
    @Override
    public QueryWrapper<Menu> handleQueryWrapper(MenuQuery query) {
        QueryWrapper<Menu> queryWrapper = super.handleQueryWrapper(query);
        
        // 增加排序
        queryWrapper.orderByAsc("sort");
        return queryWrapper;
    }
    
    /**
     * 获取菜单树
     * @param query
     * @return
     */
    @Override
    public List<MenuTreeVO> getMenuTree(MenuQuery query) {
        List<MenuTreeVO> menuTree = new ArrayList<>();
        List<MenuVO> allMenus = list(query);
        
        if(CollectionUtil.isNotEmpty(allMenus)) {
            List<MenuTreeVO> allMenuTree = BeanUtil.copyToList(allMenus, MenuTreeVO.class);
            menuTree = buildTree(allMenuTree); // 构建树结构
        }
        
        return menuTree;
    }
    
    /**
     * 获取菜单对象的树结构
     * @param menus
     * @return
     */
    @Override
    public List<MenuTreeVO> getMenuTreeByMenu(List<Menu> menus) {
        List<MenuTreeVO> menuTree = new ArrayList<>();
        
        if(CollectionUtil.isNotEmpty(menus)) {
            List<MenuTreeVO> allMenuTree = BeanUtil.copyToList(menus, MenuTreeVO.class);
            menuTree = buildTree(allMenuTree); // 构建树结构
        }
        
        return menuTree;
    }
    
    /**
     * 构建树结构
     * @param allMenus
     * @return
     */
    private List<MenuTreeVO> buildTree(List<MenuTreeVO> allMenus) {
        List<MenuTreeVO> menuTree = new ArrayList<>();
        
        if(CollectionUtil.isEmpty(allMenus)) {
            return null;
        }
        
        // 将所有菜单放入map中，方便查找
        Map<Long, MenuTreeVO> allMenuMap = allMenus.stream().collect(Collectors.toMap(m -> m.getId(), m -> m));
        
        allMenus.forEach(m -> {
            Long parentId = m.getParentId();
            if(parentId == null || ROOT_MENU_ID.equals(parentId)) {
                menuTree.add(m); // 根菜单
            } else {
                MenuTreeVO parentMenu = allMenuMap.get(parentId);
                if(parentMenu != null) {
                    List<MenuTreeVO> children = parentMenu.getChildren();
                    if (children == null) {
                        children = new ArrayList<>();
                        parentMenu.setChildren(children);
                    }
                    children.add(m); // 加入到父菜单中的子菜单中
                }
            }
        });
        
        return menuTree;
    }
    
    /**
     * 根据id集合获取菜单对象（是否启用）
     * @param ids 菜单ID
     * @param isEnable 是否启用
     * @return
     */
    @Override
    public List<Menu> listMenuByIds(List<Long> ids, Boolean isEnable) {
        if(CollectionUtil.isNotEmpty(ids)) {
            // 查询是否启用的菜单对象
            LambdaQueryWrapper<Menu> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.in(Menu::getId, ids)
                    .eq(Menu::getEnabled, isEnable ? 1 : 0);
            return list(queryWrapper);
        } else {
            return Collections.emptyList();
        }
    }
    
    /**
     * 是否存在该权限字符的菜单
     * @param permission 权限字符
     * @return
     */
    @Override
    public boolean isExistByPermission(String permission) {
        LambdaQueryWrapper<Menu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Menu::getPermission, permission);
        
        return count(queryWrapper) > 0;
    }
    
    /**
     * 切换启用状态
     * @param id 菜单ID
     */
    @Override
    public void switchEnable(Long id) {
        Menu oldMenu = getById(id);
        if(oldMenu == null) {
            throw new RuntimeException("菜单不存在");
        }
        
        Menu newMenu = new Menu();
        newMenu.setId(id);
        newMenu.setEnabled(YesOrNoEnum.YES.getValue().equals(oldMenu.getEnabled()) ? YesOrNoEnum.NO.getValue() : YesOrNoEnum.YES.getValue()); // 状态取反
        this.updateById(newMenu);
    }
}
