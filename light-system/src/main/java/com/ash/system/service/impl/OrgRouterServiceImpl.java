package com.ash.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ash.system.entity.OrgRouter;
import com.ash.system.entity.User;
import com.ash.system.pojo.dto.OrgRouterDTO;
import com.ash.system.pojo.query.OrgRouterQuery;
import com.ash.system.pojo.vo.OrgRouterVO;
import com.ash.system.mapper.OrgRouterMapper;
import com.ash.system.pojo.vo.UserVO;
import com.ash.system.service.OrgRouterService;
import com.ash.system.service.UserService;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* 组织-负责人关联关系表 服务实现类
*/
@Service
public class OrgRouterServiceImpl extends BaseServiceImpl<OrgRouterMapper, OrgRouter, OrgRouterDTO, OrgRouterVO, OrgRouterQuery> implements OrgRouterService {

    @Autowired
    private UserService userService;

    /**
     * 给某个组织添加负责人关联关系
     * @param orgId 组织ID
     * @param routerUserIds 负责人ID集合
     */
    @Override
    public void addRelationForOrg(Long orgId, List<Long> routerUserIds) {
        if (CollectionUtil.isNotEmpty(routerUserIds)) {
            List<OrgRouter> routers = routerUserIds.stream().map(userId -> {
                OrgRouter router = new OrgRouter();
                router.setOrgId(orgId);
                router.setRouterUserId(userId);
                return router;
            }).collect(Collectors.toList());

            if (CollectionUtil.isNotEmpty(routers)) {
                this.saveBatch(routers);
            }
        }
    }

    /**
     * 删除组织所有的负责人关联关系
     * @param orgId 组织ID
     */
    @Override
    public void deleteByOrgId(Long orgId) {
        LambdaQueryWrapper<OrgRouter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrgRouter::getOrgId, orgId);
        remove(queryWrapper);
    }

    /**
     * 批量删除组织所有的负责人关联关系
     * @param orgIds 组织ID列表
     */
    @Override
    public void deleteByOrgIds(List<Long> orgIds) {
        if (CollectionUtil.isNotEmpty(orgIds)) {
            LambdaQueryWrapper<OrgRouter> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.in(OrgRouter::getOrgId, orgIds);
            remove(queryWrapper);
        }
    }

    /**
     * 更新组织的负责人关联关系（差量更新，只删除/新增变化的部分）
     * @param orgId 组织ID
     * @param routerUserIds 负责人ID集合
     */
    @Override
    public void updateForOrg(Long orgId, List<Long> routerUserIds) {
        List<Long> oldUserIds = listRouterUserIdsByOrgId(orgId);
        HashSet<Long> oldUserIdsSet = new HashSet<>();
        if (CollectionUtil.isNotEmpty(oldUserIds)) {
            oldUserIdsSet.addAll(oldUserIds);
        }

        HashSet<Long> newUserIdsSet = new HashSet<>();
        if (CollectionUtil.isNotEmpty(routerUserIds)) {
            newUserIdsSet.addAll(routerUserIds);
        }

        // 找到要删除的负责人ID
        if (CollectionUtil.isNotEmpty(oldUserIdsSet)) {
            HashSet<Long> deleteIds = new HashSet<>(oldUserIdsSet);
            deleteIds.removeAll(newUserIdsSet);

            if (CollectionUtil.isNotEmpty(deleteIds)) {
                LambdaQueryWrapper<OrgRouter> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(OrgRouter::getOrgId, orgId)
                        .in(OrgRouter::getRouterUserId, new ArrayList<>(deleteIds));
                remove(queryWrapper);
            }
        }

        // 找到要新增的负责人ID
        if (CollectionUtil.isNotEmpty(newUserIdsSet)) {
            HashSet<Long> addIds = new HashSet<>(newUserIdsSet);
            addIds.removeAll(oldUserIdsSet);

            addRelationForOrg(orgId, new ArrayList<>(addIds));
        }
    }

    /**
     * 获取组织关联的负责人ID列表
     * @param orgId 组织ID
     * @return 负责人ID列表
     */
    @Override
    public List<Long> listRouterUserIdsByOrgId(Long orgId) {
        LambdaQueryWrapper<OrgRouter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrgRouter::getOrgId, orgId);
        List<OrgRouter> list = list(queryWrapper);

        return list.stream().map(OrgRouter::getRouterUserId).distinct().collect(Collectors.toList());
    }

    /**
     * 批量获取组织关联的负责人列表
     * @param orgId 组织ID
     * @return
     */
    @Override
    public List<UserVO> listRouterUsersByOrgId(Long orgId) {
        List<Long> userIds = listRouterUserIdsByOrgId(orgId);
        if (CollectionUtil.isNotEmpty(userIds)) {
            List<User> userList = userService.listByIds(userIds);

            if (CollectionUtil.isNotEmpty(userList)) {
                return userList.stream().map(user -> {
                    UserVO userVO = new UserVO();
                    BeanUtil.copyProperties(user, userVO);
                    return userVO;
                }).collect(Collectors.toList());
            }
        }

        return Collections.emptyList();
    }

    /**
     * 批量获取组织关联的负责人ID列表
     * @param orgIds 组织ID列表
     * @return 组织ID -> 负责人ID列表的映射
     */
    @Override
    public Map<Long, List<Long>> listRouterUserIdsByOrgIds(List<Long> orgIds) {
        if (CollectionUtil.isEmpty(orgIds)) {
            return new HashMap<>();
        }
        LambdaQueryWrapper<OrgRouter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(OrgRouter::getOrgId, orgIds);
        List<OrgRouter> list = list(queryWrapper);

        return list.stream().collect(Collectors.groupingBy(
                OrgRouter::getOrgId,
                Collectors.mapping(OrgRouter::getRouterUserId, Collectors.toList())
        ));
    }

    /**
     * 批量获取组织关联的负责人列表
     * @param orgIds 组织ID列表
     * @return 组织ID -> 负责人列表的映射
     */
    @Override
    public Map<Long, List<UserVO>> listRouterUsersByOrgIds(List<Long> orgIds) {
        if (CollectionUtil.isEmpty(orgIds)) {
            return Collections.emptyMap();
        }

        // 查询所有组织的负责人关联关系
        LambdaQueryWrapper<OrgRouter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(OrgRouter::getOrgId, orgIds);
        List<OrgRouter> routerList = list(queryWrapper);

        if (CollectionUtil.isEmpty(routerList)) {
            return Collections.emptyMap();
        }

        // 收集所有负责人ID
        List<Long> routerUserIds = routerList.stream()
                .map(OrgRouter::getRouterUserId)
                .distinct()
                .collect(Collectors.toList());

        // 批量查询用户信息
        List<User> users = userService.listByIds(routerUserIds);
        Map<Long, UserVO> userMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(users)) {
            for (User user : users) {
                UserVO userVO = BeanUtil.copyProperties(user, UserVO.class);
                userMap.put(user.getId(), userVO);
            }
        }

        // 按orgId分组，构建返回结果
        Map<Long, List<UserVO>> result = new HashMap<>();
        for (OrgRouter router : routerList) {
            Long orgId = router.getOrgId();
            Long userId = router.getRouterUserId();

            UserVO userVO = userMap.get(userId);
            if (userVO != null) {
                result.computeIfAbsent(orgId, k -> new ArrayList<>()).add(userVO);
            }
        }

        return result;
    }
}
