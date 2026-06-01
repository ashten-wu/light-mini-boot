package com.ash.system.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ash.system.entity.UserOrg;
import com.ash.system.mapper.UserOrgMapper;
import com.ash.system.observer.UserRelationObserver;
import org.springframework.beans.factory.annotation.Autowired;
import com.ash.system.pojo.dto.UserOrgDTO;
import com.ash.system.pojo.query.UserOrgQuery;
import com.ash.system.pojo.vo.UserOrgVO;
import com.ash.system.service.UserOrgService;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
* 用户-机构关联表 服务实现类
*/
@Service
public class UserOrgServiceImpl extends BaseServiceImpl<UserOrgMapper, UserOrg, UserOrgDTO, UserOrgVO, UserOrgQuery>
        implements UserOrgService, UserRelationObserver {

    @Autowired
    private UserOrgMapper userOrgMapper;

    /**
     * 给用户批量新增机构关联关系
     * @param userId 用户ID
     * @param orgIds 机构ID集合
     */
    @Override
    public void addBatchForUser(Long userId, List<Long> orgIds) {
        if (CollectionUtil.isNotEmpty(orgIds)) {
            List<UserOrg> userOrgs = orgIds.stream().map(orgId -> {
                UserOrg userOrg = new UserOrg();
                userOrg.setUserId(userId);
                userOrg.setOrgId(orgId);
                return userOrg;
            }).collect(Collectors.toList());

            if (CollectionUtil.isNotEmpty(userOrgs)) {
                this.saveBatch(userOrgs);
            }
        }
    }

    /**
     * 删除用户所有机构关联关系
     * @param userId 用户ID
     */
    @Override
    public void deleteByUserId(Long userId) {
        LambdaQueryWrapper<UserOrg> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserOrg::getUserId, userId);
        remove(queryWrapper);
    }

    /**
     * 据机构删除机构用户关系
     * @param orgId
     */
    @Override
    public void deleteByOrgId(Long orgId) {
        if (orgId == null) return;
        LambdaQueryWrapper<UserOrg> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserOrg::getOrgId, orgId);
        remove(queryWrapper);
    }

    /**
     * 根据多个机构ID批量删除机构关联关系
     * @param orgIds 机构ID集合
     */
    @Override
    public void deleteByOrgIds(List<Long> orgIds) {
        if (CollectionUtil.isNotEmpty(orgIds)) {
            LambdaQueryWrapper<UserOrg> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.in(UserOrg::getOrgId, orgIds);
            remove(queryWrapper);
        }
    }

    /**
     * 删除用户部分机构关联关系
     * @param userId 用户ID
     * @param orgIds 机构ID集合
     */
    @Override
    public void deleteBatchByIds(Long userId, Collection<Long> orgIds) {
        if (CollectionUtil.isNotEmpty(orgIds)) {
            LambdaQueryWrapper<UserOrg> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(UserOrg::getUserId, userId)
                    .in(UserOrg::getOrgId, orgIds);
            remove(queryWrapper);
        }
    }

    /**
     * 更新用户机构关联关系
     * @param userId 用户ID
     * @param orgIds 机构ID集合
     */
    @Override
    public void updateBatchForUser(Long userId, List<Long> orgIds) {
        Set<Long> oldOrgIds = listOrgIdsByUserId(userId);
        Set<Long> nowOrgIds = new HashSet<>();
        if (CollectionUtil.isNotEmpty(orgIds)) {
            nowOrgIds.addAll(orgIds);
        }

        if (CollectionUtil.isNotEmpty(oldOrgIds)) {
            Set<Long> deleteOrgIds = new HashSet<>(oldOrgIds);
            deleteOrgIds.removeAll(nowOrgIds);
            deleteBatchByIds(userId, deleteOrgIds);
        }

        if (CollectionUtil.isNotEmpty(nowOrgIds)) {
            Set<Long> addOrgIds = new HashSet<>(nowOrgIds);
            addOrgIds.removeAll(oldOrgIds);
            addBatchForUser(userId, new ArrayList<>(addOrgIds));
        }
    }

    /**
     * 获取用户关联的所有机构ID
     * @param userId 用户ID
     * @return 机构ID集合
     */
    @Override
    public Set<Long> listOrgIdsByUserId(Long userId) {
        LambdaQueryWrapper<UserOrg> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserOrg::getUserId, userId);
        List<UserOrg> list = list(queryWrapper);

        if (CollectionUtil.isNotEmpty(list)) {
            return list.stream().map(UserOrg::getOrgId).collect(Collectors.toSet());
        }
        return new HashSet<>();
    }

    /**
     * 批量获取用户所有机构ID，且分组
     * @param userIds 用户ID集合
     * @return
     */
    @Override
    public Map<Long, List<Long>> findOrgIdMap(List<Long> userIds) {
        if (CollectionUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }

        LambdaQueryWrapper<UserOrg> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(UserOrg::getUserId, UserOrg::getOrgId);
        queryWrapper.in(UserOrg::getUserId, userIds);
        List<UserOrg> list = list(queryWrapper);

        Map<Long, LinkedHashSet<Long>> tempMap = new LinkedHashMap<>();

        // 保证每个用户都有一个空列表
        for (Long userId : userIds) {
            tempMap.putIfAbsent(userId, new LinkedHashSet<>());
        }

        if (CollectionUtil.isNotEmpty(list)) {
            for (UserOrg userOrg : list) {
                tempMap.computeIfAbsent(userOrg.getUserId(), key -> new LinkedHashSet<>()).add(userOrg.getOrgId());
            }
        }

        Map<Long, List<Long>> orgIdMap = new LinkedHashMap<>();
        tempMap.forEach((userId, orgIdSet) -> orgIdMap.put(userId, new ArrayList<>(orgIdSet)));
        return orgIdMap;
    }

    /**
     * 根据机构ID获取用户ID
     * @param orgId
     * @return
     */
    @Override
    public List<Long> findUserIdByOrgId(Long orgId) {
        if (orgId == null) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<UserOrg> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(UserOrg::getUserId)
                .eq(UserOrg::getOrgId, orgId);
        List<UserOrg> list = list(queryWrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            return list.stream().map(UserOrg::getUserId).collect(Collectors.toList());
        } else {
            return Collections.emptyList();
        }
    }

    /**
     * 根据机构ID集合获取用户ID
     * @param orgIds 机构ID集合
     * @return
     */
    @Override
    public List<Long> findUserIdByOrgIds(List<Long> orgIds) {
        if (CollectionUtil.isNotEmpty(orgIds)) {
            LambdaQueryWrapper<UserOrg> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.select(UserOrg::getUserId)
                    .in(UserOrg::getOrgId, orgIds);

            List<UserOrg> list = list(queryWrapper);
            if (CollectionUtil.isNotEmpty(list)) {
                return list.stream().map(UserOrg::getUserId).collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }

    /**
     * 批量统计机构的用户数（仅直接关联）
     * @param orgIds 机构ID集合
     * @return 机构ID -> 用户数的映射
     */
    @Override
    public Map<Long, Long> countUsersByOrgIds(List<Long> orgIds) {
        if (CollectionUtil.isEmpty(orgIds)) {
            return Collections.emptyMap();
        }

        LambdaQueryWrapper<UserOrg> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(UserOrg::getOrgId);
        queryWrapper.in(UserOrg::getOrgId, orgIds);
        List<UserOrg> list = list(queryWrapper);

        if (CollectionUtil.isEmpty(list)) {
            return Collections.emptyMap();
        }

        // 按orgId分组并统计每个机构的用户数
        return list.stream()
                .collect(Collectors.groupingBy(UserOrg::getOrgId, Collectors.counting()));
    }

    /**
     * 统计某个组织及其所有子孙组织下的用户数（去重）
     * @param orgId 组织ID
     * @return 用户数
     */
    @Override
    public Long countUsersByOrgIdWithChildren(Long orgId) {
        if (orgId == null) {
            return 0L;
        }
        Long count = userOrgMapper.countUsersByOrgIdWithChildren(orgId);
        return count != null ? count : 0L;
    }

    /**
     * 批量统计多个组织及其所有子孙组织下的用户数（去重）
     * @param orgIds 组织ID列表
     * @return 组织ID -> 用户数的映射
     */
    @Override
    public Map<Long, Long> countUsersByOrgIdsWithChildren(List<Long> orgIds) {
        if (CollectionUtil.isEmpty(orgIds)) {
            return Collections.emptyMap();
        }

        List<Map<String, Object>> resultList = userOrgMapper.countUsersByOrgIdsWithChildren(orgIds);
        if (CollectionUtil.isEmpty(resultList)) {
            return Collections.emptyMap();
        }

        Map<Long, Long> resultMap = new HashMap<>();
        for (Map<String, Object> map : resultList) {
            Long orgId = ((Number) map.get("orgId")).longValue();
            Long userCount = ((Number) map.get("userCount")).longValue();
            resultMap.put(orgId, userCount);
        }
        return resultMap;
    }
}
