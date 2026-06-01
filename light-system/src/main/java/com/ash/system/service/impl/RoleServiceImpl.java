package com.ash.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ash.common.core.domain.login.LoginMenuTree;
import com.ash.common.core.domain.login.LoginRole;
import com.ash.common.core.enums.YesOrNoEnum;
import com.ash.common.core.exception.TipException;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.ash.system.entity.Menu;
import com.ash.system.entity.Role;
import com.ash.system.mapper.RoleMapper;
import com.ash.system.pojo.dto.RoleDTO;
import com.ash.system.pojo.query.RoleQuery;
import com.ash.system.pojo.vo.MenuTreeVO;
import com.ash.system.pojo.vo.RoleSimpleVO;
import com.ash.system.pojo.vo.RoleVO;
import com.ash.system.service.MenuService;
import com.ash.system.service.RoleMenuService;
import com.ash.system.service.RoleService;
import com.ash.system.service.UserRoleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
* 角色表 服务实现类
* @author Create by generator at 2025/4/17
*/
@Service
public class RoleServiceImpl extends BaseServiceImpl<RoleMapper, Role, RoleDTO, RoleVO, RoleQuery> implements RoleService {
    
    @Autowired
    private UserRoleService userRoleService;
    
    @Autowired
    private RoleMenuService roleMenuService;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Autowired
    private MenuService menuService;
    
    /**
     * 新增前的一些处理
     * @param dto 传输对象
     * @return
     */
    @Override
    public RoleDTO beforeAddHandler(RoleDTO dto) {
        String code = dto.getCode();
        if(StrUtil.isNotBlank(code)) {
            Role role = this.getRoleByCode(code);
            if(role != null) {
                throw new TipException("角色编码已存在，请重新填写");
            }
        }
        
        Integer enabled = dto.getEnabled();
        if(ObjectUtil.isNull(enabled)) {
            dto.setEnabled(YesOrNoEnum.YES.getValue()); // 默认启用
        }
        
        return dto;
    }
    
    /**
     * 更新前的一些处理
     * @param dto 传输对象
     * @return
     */
    @Override
    public RoleDTO beforeUpdateHandler(RoleDTO dto) {
        Long id = dto.getId();
        Role role = getById(id);
        
        if(ObjectUtil.isNull(role)) {
            throw new RuntimeException("角色不存在");
        }
        
        // 比较编码
        String code = dto.getCode();
        if(StrUtil.isNotBlank(code)) {
            String oldCode = role.getCode();
            if(!StrUtil.equals(oldCode, code)) {
                Role one = this.getRoleByCode(code);
                if (one != null) {
                    throw new TipException("角色编码已存在，请重新填写");
                }
            }
        }
        
        return dto;
    }
    
    /**
     * 新增后的一些处理
     * @param entity 实体
     * @param dto 传输对象
     */
    @Override
    public void afterAddHandler(Role entity, RoleDTO dto) {
        Long roleId = entity.getId();
        
        // 新增角色-菜单关联关系
        List<Long> menuIds = dto.getMenuIds();
        roleMenuService.addRelationForRole(roleId, menuIds);
    }
    
    /**
     * 更新后的一些处理
     * @param rawEntity 原始实体
     * @param newEntity 新的实体
     * @param dto 传输对象
     */
    @Override
    public void afterUpdateHandler(Role rawEntity, Role newEntity, RoleDTO dto) {
        Long roleId = rawEntity.getId();
        
        // 更新角色-菜单关联关系
        List<Long> menuIds = dto.getMenuIds();
        roleMenuService.updateForRole(roleId, menuIds);
    }
    
    /**
     * 删除后的一些处理
     * @param entity 被删除的实体
     */
    @Override
    public void afterDeleteHandler(Role entity) {
        // 删除用户-角色关联关系
        userRoleService.deleteByRoleId(entity.getId());
        
        // 删除角色-菜单关联关系
        roleMenuService.deleteByRoleId(entity.getId());
    }
    
    /**
     * 单个查询后的一些处理
     * @param entity 实体
     * @return
     */
    @Override
    public RoleVO afterQueryHandler(Role entity) {
        RoleVO vo = BeanUtil.copyProperties(entity, RoleVO.class);
        Long id = vo.getId();
        
        // 统计角色关联的用户数量
        long userCount = userRoleService.countUserByRoleId(id);
        vo.setUserCount(userCount);
        
        // 添加角色关联的菜单ID
        List<Long> menusIds = roleMenuService.listMenuIdsByRoleId(id);
        vo.setMenuIds(menusIds);
        
        return vo;
    }
    
    /**
     * 多个查询后的一些处理
     * @param list 实体list
     * @return
     */
    @Override
    public List<RoleVO> afterQueryHandler(List<Role> list) {
        List<RoleVO> roleVOS = BeanUtil.copyToList(list, RoleVO.class);
        
        roleVOS.forEach(vo -> {
            // 统计角色关联的用户数量
            long userCount = userRoleService.countUserByRoleId(vo.getId());
            vo.setUserCount(userCount);
        });
        
        return roleVOS;
    }
    
    /**
     * 根据角色编码获取角色
     * @param code 角色编码
     * @return
     */
    @Override
    public Role getRoleByCode(String code) {
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Role::getCode, code);
        return getOne(queryWrapper, false);
    }
    
    /**
     * 根据角色编码集合获取角色
     * @param codes
     * @return
     */
    @Override
    public List<RoleVO> listRoleByCodes(List<String> codes) {
        if (CollectionUtil.isNotEmpty(codes)) {
            LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.in(Role::getCode, codes);
            
            List<Role> list = list(queryWrapper);
            List<RoleVO> roleVOS = BeanUtil.copyToList(list, RoleVO.class);
            return roleVOS;
        } else {
            return Collections.emptyList();
        }
    }
    
    /**
     * 根据角色ID集合获取角色简单信息列表
     * @param roleIds 角色ID集合
     * @return
     */
    @Override
    public List<RoleSimpleVO> listRoleSimpleByIds(List<Long> roleIds) {
        if(CollectionUtil.isNotEmpty(roleIds)) {
            return roleMapper.selectRoleSimpleByIds(roleIds);
        }
        return Collections.emptyList();
    }
    
    /**
     * 获取角色的简单信息
     * @param id 角色ID
     * @return
     */
    @Override
    public RoleSimpleVO getRoleSimpleById(Long id) {
        return roleMapper.selectRoleSimpleById(id);
    }
    
    /**
     * 获取登录角色
     * @param id 当前登录角色ID
     * @return
     */
    @Override
    public LoginRole getLoginRole(Long id) {
        RoleSimpleVO roleSimpleVo = this.getRoleSimpleById(id);
        
        // 构建登录角色集合
        // 新建一个登录角色
        LoginRole loginRoleVo = new LoginRole();
        BeanUtil.copyProperties(roleSimpleVo, loginRoleVo);
        
        // 构建角色的菜单树
        List<Menu> menus = roleSimpleVo.getMenus(); // 角色的所有菜单
        List<MenuTreeVO> menuTreeVos = menuService.getMenuTreeByMenu(menus);
        List<LoginMenuTree> loginMenuTrees = BeanUtil.copyToList(menuTreeVos, LoginMenuTree.class);
        loginRoleVo.setMenus(loginMenuTrees);
        
        // 获取角色的权限字符
        List<String> permissions = menus.stream().map(Menu::getPermission)
                .filter(p -> StrUtil.isNotBlank(p))
                .collect(Collectors.toList());
        loginRoleVo.setPermissions(permissions);
        
        return loginRoleVo;
    }
    
    /**
     * 切换启用状态
     * @param id 角色ID
     */
    @Override
    public void switchEnable(Long id) {
        Role role = this.getById(id);
        if(ObjectUtil.isNull(role)) {
            throw new RuntimeException("角色不存在");
        }
        
        Role newRole = new Role();
        newRole.setId(id);
        newRole.setEnabled(YesOrNoEnum.YES.getValue().equals(role.getEnabled()) ? YesOrNoEnum.NO.getValue() : YesOrNoEnum.YES.getValue());
        
        this.updateById(newRole);
    }
    
    /**
     * 初始化角色
     */
    @Override
    public void initDefaultRole() {
    
    }
}
