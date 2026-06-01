package com.ash.system.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.ash.system.entity.UserSystemScope;
import com.ash.system.mapper.UserSystemScopeMapper;
import com.ash.system.observer.UserRelationObserver;
import com.ash.system.pojo.dto.UserSystemScopeBatchDTO;
import com.ash.system.pojo.dto.UserSystemScopeDTO;
import com.ash.system.pojo.query.UserSystemScopeQuery;
import com.ash.system.pojo.vo.UserSystemScopeSelectedVO;
import com.ash.system.pojo.vo.UserSystemScopeVO;
import com.ash.system.service.UserSystemScopeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户系统资源权限表服务实现类
 */
@Service
public class UserSystemScopeServiceImpl extends BaseServiceImpl<UserSystemScopeMapper, UserSystemScope, UserSystemScopeDTO, UserSystemScopeVO, UserSystemScopeQuery>
        implements UserSystemScopeService, UserRelationObserver {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSave(UserSystemScopeBatchDTO dto) {
        validateBatch(dto);

        LambdaQueryWrapper<UserSystemScope> queryWrapper = new LambdaQueryWrapper<UserSystemScope>()
                .eq(UserSystemScope::getUserId, dto.getUserId())
                .eq(UserSystemScope::getSystemId, dto.getSystemId());

        Set<Long> targetIds = compressResourceIds(dto.getResourceIds());
        List<UserSystemScope> existedList = list(queryWrapper);
        if (CollectionUtil.isEmpty(existedList)) {
            insertNewScopes(dto, targetIds);
            return;
        }

        Set<Long> existedIds = existedList.stream()
                .map(UserSystemScope::getResourceId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Long> toInsert = new HashSet<>(targetIds);
        toInsert.removeAll(existedIds);

        Set<Long> toDelete = new HashSet<>(existedIds);
        toDelete.removeAll(targetIds);

        if (CollectionUtil.isNotEmpty(toDelete)) {
            List<Long> deleteIds = existedList.stream()
                    .filter(item -> toDelete.contains(item.getResourceId()))
                    .map(UserSystemScope::getId)
                    .collect(Collectors.toList());
            removeByIds(deleteIds);
        }

        insertNewScopes(dto, toInsert);
    }

    @Override
    public List<UserSystemScopeSelectedVO> listSelected(UserSystemScopeQuery query) {
        LambdaQueryWrapper<UserSystemScope> wrapper = new LambdaQueryWrapper<UserSystemScope>()
                .eq(Objects.nonNull(query.getUserId()), UserSystemScope::getUserId, query.getUserId())
                .eq(Objects.nonNull(query.getSystemId()), UserSystemScope::getSystemId, query.getSystemId())
                .orderByAsc(UserSystemScope::getId);
        List<UserSystemScope> list = list(wrapper);
        if (CollectionUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(item -> {
            UserSystemScopeSelectedVO vo = new UserSystemScopeSelectedVO();
            vo.setId(item.getId());
            vo.setUserId(item.getUserId());
            vo.setSystemId(item.getSystemId());
            vo.setSystemCode(item.getSystemCode());
            vo.setResourceId(item.getResourceId());
            return vo;
        }).collect(Collectors.toList());
    }

    private void insertNewScopes(UserSystemScopeBatchDTO dto, Collection<Long> resourceIds) {
        if (CollectionUtil.isEmpty(resourceIds)) {
            return;
        }
        List<UserSystemScope> scopes = new ArrayList<>(resourceIds.size());
        for (Long resourceId : resourceIds) {
            UserSystemScope scope = new UserSystemScope();
            scope.setUserId(dto.getUserId());
            scope.setSystemId(dto.getSystemId());
            scope.setSystemCode(dto.getSystemCode());
            scope.setResourceId(resourceId);
            scopes.add(scope);
        }
        saveBatch(scopes);
    }

    private void validateBatch(UserSystemScopeBatchDTO dto) {
        if (Objects.isNull(dto)) {
            throw new RuntimeException("参数不能为空");
        }
        if (Objects.isNull(dto.getUserId())) {
            throw new RuntimeException("用户ID不能为空");
        }
        if (Objects.isNull(dto.getSystemId())) {
            throw new RuntimeException("系统ID不能为空");
        }
        if (Objects.isNull(dto.getResourceIds())) {
            throw new RuntimeException("树节点ID不能为空");
        }
    }

    private Set<Long> compressResourceIds(Collection<Long> resourceIds) {
        if (CollectionUtil.isEmpty(resourceIds)) {
            return Collections.emptySet();
        }
        return resourceIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(HashSet::new));
    }

    /**
     * 根据用户ID删除资源关联关系
     * @param userId
     */
    @Override
    public void deleteByUserId(Long userId) {
        LambdaQueryWrapper<UserSystemScope> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserSystemScope::getUserId, userId);
        remove(queryWrapper);
    }
}
