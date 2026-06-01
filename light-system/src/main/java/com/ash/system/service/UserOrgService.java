package com.ash.system.service;

import com.ash.common.mybatis.service.BaseService;
import com.ash.system.entity.UserOrg;
import com.ash.system.pojo.dto.UserOrgDTO;
import com.ash.system.pojo.query.UserOrgQuery;
import com.ash.system.pojo.vo.UserOrgVO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
* 用户-机构关联表 服务类
*/
public interface UserOrgService extends BaseService<UserOrg, UserOrgDTO, UserOrgVO, UserOrgQuery> {

    /**
     * 给用户添加多个机构关联关系
     * @param userId 用户ID
     * @param orgIds 机构ID集合
     */
    void addBatchForUser(Long userId, List<Long> orgIds);

    /**
     * 根据机构删除机构用户关系
     * @param orgId
     */
    void deleteByOrgId(Long orgId);

    /**
     * 根据多个机构ID批量删除机构关联关系
     * @param orgIds 机构ID集合
     */
    void deleteByOrgIds(List<Long> orgIds);

    /**
     * 删除用户部分机构关联关系
     * @param userId 用户ID
     * @param orgIds 机构ID集合
     */
    void deleteBatchByIds(Long userId, Collection<Long> orgIds);

    /**
     * 更新用户机构关联关系
     * @param userId 用户ID
     * @param orgIds 机构ID集合
     */
    void updateBatchForUser(Long userId, List<Long> orgIds);

    /**
     * 获取用户所有机构ID
     * @param userId 用户ID
     * @return 机构ID集合
     */
    Set<Long> listOrgIdsByUserId(Long userId);

    /**
     * 批量获取用户所有机构ID，且分组
     * @param userIds 用户ID集合
     * @return 用户ID-机构ID集合
     */
    Map<Long, List<Long>> findOrgIdMap(List<Long> userIds);

    /**
     * 获取机构所有用户ID
     * @param orgId
     * @return
     */
    List<Long> findUserIdByOrgId(Long orgId);

    /**
     * 获取多个机构所有用户ID
     * @param orgIds 机构ID集合
     * @return 机构ID-用户ID集合
     */
    List<Long> findUserIdByOrgIds(List<Long> orgIds);

    /**
     * 批量统计机构的用户数（仅直接关联）
     * @param orgIds 机构ID集合
     * @return 机构ID -> 用户数的映射
     */
    Map<Long, Long> countUsersByOrgIds(List<Long> orgIds);

    /**
     * 统计某个组织及其所有子孙组织下的用户数（去重）
     * @param orgId 组织ID
     * @return 用户数
     */
    Long countUsersByOrgIdWithChildren(Long orgId);

    /**
     * 批量统计多个组织及其所有子孙组织下的用户数（去重）
     * @param orgIds 组织ID列表
     * @return 组织ID -> 用户数的映射
     */
    Map<Long, Long> countUsersByOrgIdsWithChildren(List<Long> orgIds);
}
