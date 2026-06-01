package com.ash.system.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.ash.system.entity.UserRole;
import com.ash.system.pojo.dto.UserRoleDTO;
import com.ash.system.pojo.query.UserRoleQuery;
import com.ash.system.pojo.vo.UserRoleVO;
import com.ash.system.mapper.UserRoleMapper;
import com.ash.system.service.UserRoleService;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
* 用户-角色关联表 服务实现类
* @author Create by generator at 2025/4/17
*/
@Service
public class UserRoleServiceImpl extends BaseServiceImpl<UserRoleMapper, UserRole, UserRoleDTO, UserRoleVO, UserRoleQuery> implements UserRoleService {
    
    /**
     * 给用户批量新增角色关联关系
     * @param userId 用户ID
     * @param roleIds 角色ID集合
     */
    @Override
    public void addBatchForUser(Long userId, List<Long> roleIds) {
        if (CollectionUtil.isNotEmpty(roleIds)) {
            // 构建关联关系
            List<UserRole> userRoles = roleIds.stream().map(roleId -> {
                UserRole userRole = new UserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                
                return userRole;
            }).collect(Collectors.toList());
            
            // 批量新增
            if(CollectionUtil.isNotEmpty(userRoles)) {
                this.saveBatch(userRoles);
            }
        }
    }
    
    /**
     * 给角色批量新增用户关联关系
     * @param roleId 角色ID
     * @param userIds 用户ID集合
     */
    @Override
    public void addBatchForRole(Long roleId, List<Long> userIds) {
        if(CollectionUtil.isNotEmpty(userIds)) {
            // 构建关联关系
            List<UserRole> userRoles = userIds.stream().map(userId -> {
                UserRole userRole = new UserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                
                return userRole;
            }).collect(Collectors.toList());
            
            if(CollectionUtil.isNotEmpty(userRoles)) {
                this.saveBatch(userRoles); // 批量新增
            }
        }
    }
    
    /**
     * 删除用户的所有角色关联关系
     * @param userId 用户ID
     */
    @Override
    public void deleteByUserId(Long userId) {
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, userId);
        
        remove(queryWrapper);
    }
    
    /**
     * 删除角色的所有用户关联关系
     * @param roleId 角色ID
     */
    @Override
    public void deleteByRoleId(Long roleId) {
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getRoleId, roleId);
        
        remove(queryWrapper);
    }
    
    /**
     * 删除用户某些角色ID
     * @param userId 用户ID
     * @param roleIds 角色ID
     */
    @Override
    public void deleteBatchByIds(Long userId, Collection<Long> roleIds) {
        if(CollectionUtil.isNotEmpty(roleIds)) {
            LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(UserRole::getUserId, userId)
                    .in(UserRole::getRoleId, roleIds);
            remove(queryWrapper);
        }
    }
    
    /**
     * 更新用户的角色关联关系
     * @param userId 用户ID
     * @param roleIds 角色ID集合
     */
    @Override
    public void updateBatchForUser(Long userId, List<Long> roleIds) {
        Set<Long> oldRoleIds = listRoleIdsByUserId(userId);
        Set<Long> nowRoleIds = new HashSet<>(); // 当前角色ID
        if(CollectionUtil.isNotEmpty(roleIds)) {
            nowRoleIds.addAll(roleIds);
        }
        
        // 找到需要删除的关联关系
        if (CollectionUtil.isNotEmpty(oldRoleIds)) {
            Set<Long> deleteRoleIds = new HashSet<>(oldRoleIds);
            deleteRoleIds.removeAll(nowRoleIds); // 排除掉和当前角色ID相同的ID，就是要删除的ID
            
            // 删除关联关系
            deleteBatchByIds(userId, deleteRoleIds);
        }
        
        // 找到需要新增的关联关系
        if(CollectionUtil.isNotEmpty(nowRoleIds)) {
            Set<Long> addRoleIds = new HashSet<>(nowRoleIds);
            addRoleIds.removeAll(oldRoleIds); // 排除掉和之前角色ID相同的ID，就是要新增的ID
            
            // 新增
            addBatchForUser(userId, new ArrayList<>(addRoleIds));
        }
    }
    
    /**
     * 获取用户关联的所有角色ID
     * @param userId 用户ID
     * @return
     */
    @Override
    public Set<Long> listRoleIdsByUserId(Long userId) {
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, userId);
        List<UserRole> list = list(queryWrapper);
        
        if (CollectionUtil.isNotEmpty(list)) {
            Set<Long> roleIds = list.stream().map(UserRole::getRoleId).collect(Collectors.toSet());
            return roleIds;
        } else {
            return new HashSet<>();
        }
    }
    
    /**
     * 统计角色关联的用户数量
     * @param roleId 角色ID
     * @return
     */
    @Override
    public long countUserByRoleId(Long roleId) {
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole :: getRoleId, roleId);
        return count(queryWrapper);
    }
}
