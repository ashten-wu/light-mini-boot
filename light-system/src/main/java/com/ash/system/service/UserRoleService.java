package com.ash.system.service;

import com.ash.system.entity.UserRole;
import com.ash.common.mybatis.service.BaseService;
import com.ash.system.pojo.dto.UserRoleDTO;
import com.ash.system.pojo.query.UserRoleQuery;
import com.ash.system.pojo.vo.UserRoleVO;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
* 用户-角色关联表 服务类
* @author Create by generator at 2025/4/17
*/
public interface UserRoleService extends BaseService<UserRole, UserRoleDTO, UserRoleVO, UserRoleQuery> {
    
    /**
     * 给用户添加多个角色关联关系
     * @param userId 用户ID
     * @param roleIds 角色ID集合
     */
    public void addBatchForUser(Long userId, List<Long> roleIds);
    
    /**
     * 给角色添加多个用户关联关系
     * @param roleId 角色ID
     * @param userIds 用户ID集合
     */
    public void addBatchForRole(Long roleId, List<Long> userIds);
    
    /**
     * 删除用户的所有角色关联关系
     * @param userId 用户ID
     */
    public void deleteByUserId(Long userId);
    
    /**
     * 删除角色的所有用户关联关系
     * @param roleId 角色ID
     */
    public void deleteByRoleId(Long roleId);
    
    /**
     * 删除用户某些角色ID
     * @param userId 用户ID
     * @param roleIds 角色ID
     */
    public void deleteBatchByIds(Long userId, Collection<Long> roleIds);
    
    /**
     * 更新用户角色关联关系
     * @param userId 用户ID
     * @param roleIds 角色ID集合
     */
    public void updateBatchForUser(Long userId, List<Long> roleIds);
    
    /**
     * 获取用户所有的角色ID
     * @param userId 用户ID
     * @return
     */
    public Set<Long> listRoleIdsByUserId(Long userId);
    
    /**
     * 统计角色关联的用户数量
     * @param roleId 角色ID
     * @return
     */
    public long countUserByRoleId(Long roleId);
}
