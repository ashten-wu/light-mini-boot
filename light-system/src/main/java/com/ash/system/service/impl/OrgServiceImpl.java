package com.ash.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ash.common.mybatis.handler.BaseQueryHandler;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.ash.system.entity.Org;
import com.ash.system.mapper.OrgMapper;
import com.ash.system.pojo.dto.OrgDTO;
import com.ash.system.pojo.query.OrgQuery;
import com.ash.system.pojo.vo.OrgVO;
import com.ash.system.pojo.vo.UserVO;
import com.ash.system.service.OrgRouterService;
import com.ash.system.service.OrgService;
import com.ash.system.service.UserOrgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* 组织表 服务实现类
*/
@Service
public class OrgServiceImpl extends BaseServiceImpl<OrgMapper, Org, OrgDTO, OrgVO, OrgQuery> implements OrgService {

    @Autowired
    private OrgMapper orgMapper;

    @Autowired
    private OrgRouterService orgRouterService;

    @Autowired
    private UserOrgService userOrgService;

    /**
     * 新增的后置处理 - 生成path并保存组织负责人关联
     * @param entity 实体
     * @param dto 传输对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void afterAddHandler(Org entity, OrgDTO dto) {
        Long orgId = entity.getId();
        Long parentId = entity.getParentId();

        // 生成层级路径
        String path = generatePath(parentId, orgId);
        LambdaUpdateWrapper<Org> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Org::getId, orgId);
        updateWrapper.set(Org::getPath, path);
        this.update(updateWrapper);

        // 批量保存组织关联的负责人
        List<Long> routerUserIds = dto.getRouterUserIds();
        orgRouterService.addRelationForOrg(orgId, routerUserIds);
    }

    /**
     * 更新的后置处理 - 更新path和负责人关联关系
     * @param rawEntity 原始实体
     * @param newEntity 新的实体
     * @param dto 传输对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void afterUpdateHandler(Org rawEntity, Org newEntity, OrgDTO dto) {
        Long orgId = rawEntity.getId();
        Long oldParentId = rawEntity.getParentId();
        Long newParentId = newEntity.getParentId();

        // 如果父节点发生变化，需要更新path（包括所有子孙节点）
        if (!ObjectUtil.equal(oldParentId, newParentId)) {
            updatePathAndChildren(orgId, newParentId);
        }

        // 批量更新组织关联的负责人
        List<Long> routerUserIds = dto.getRouterUserIds();
        orgRouterService.updateForOrg(orgId, routerUserIds);
    }

    /**
     * 删除的后置处理 - 删除子孙机构及其负责人关联关系
     * @param entity 被删除的实体
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void afterDeleteHandler(Org entity) {
        Long orgId = entity.getId();

        // 删除当前组织关联的负责人
        orgRouterService.deleteByOrgId(orgId);

        // 删除用户机构关联关系
        userOrgService.deleteByOrgId(orgId);

        // 删除子孙机构及其负责人关联关系、用户机构关联关系
        String path = entity.getPath();
        List<Org> children = new ArrayList<>();
        if (StrUtil.isNotBlank(path)) {
            children = this.listDescendantsByPath(path);
        } else {
            // 如果没有path 用 parentId 查询
            children = orgMapper.selectDescendantsByParentId(orgId);
        }

        if (CollectionUtil.isNotEmpty(children)) {
            // 删除子孙机构的负责人关联
            List<Long> childrenOrgIds = children.stream().map(Org::getId).collect(Collectors.toList());
            orgRouterService.deleteByOrgIds(childrenOrgIds);

            // 删除子孙机构关联关系
            userOrgService.deleteByOrgIds(childrenOrgIds);

            // 删除子孙机构
            this.removeByIds(childrenOrgIds);
        }
    }

    /**
     * 单个查询后置处理 - 查询组织负责人信息
     * @param entity 实体
     * @return
     */
    @Override
    public OrgVO afterQueryHandler(Org entity) {
        OrgVO vo = super.afterQueryHandler(entity);

        // 查询组织关联的负责人ID列表
        List<UserVO> routerUsers = orgRouterService.listRouterUsersByOrgId(entity.getId());
        vo.setRouterUsers(routerUsers);
        return vo;
    }

    /**
     * 查询多个实体后置函数 - 批量查询组织负责人信息和用户数统计
     * @param list 实体list
     * @return
     */
    @Override
    public List<OrgVO> afterQueryHandler(List<Org> list) {
        if (CollectionUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        List<OrgVO> vos = BeanUtil.copyToList(list, OrgVO.class);
        List<Long> orgIds = list.stream().map(Org::getId).collect(Collectors.toList());

        // 批量统计用户数（包含子孙机构的用户数，通过SQL递归查询）
        Map<Long, Long> userCountMap = userOrgService.countUsersByOrgIdsWithChildren(orgIds);
        vos.forEach(vo -> vo.setUserCount(userCountMap.getOrDefault(vo.getId(), 0L)));

        return vos;
    }

    /**
     * 查询多个实体后置函数- 批量查询组织负责人信息和用户数统计（分页、列表生效）
     * @param list 实体list
     * @param queryHandlerClass 处理器类
     * @return
     */
    @Override
    public List<OrgVO> afterQueryHandler(List<Org> list, Class<? extends BaseQueryHandler<Org, OrgVO>> queryHandlerClass) {
        if (queryHandlerClass == null) {
            return this.afterQueryHandler(list);
        } else {
            return super.afterQueryHandler(list, queryHandlerClass);
        }
    }

    /**
     * 构建查询条件（对外实现）
     * @param query 查询参数
     * @return
     */
    @Override
    public QueryWrapper<Org> handleQueryWrapper(OrgQuery query) {
        QueryWrapper<Org> queryWrapper = super.handleQueryWrapper(query);

        Boolean isRoot = query.getIsRoot();
        if (isRoot != null && isRoot) {
            // 只查询根
            queryWrapper.lambda().isNull(Org::getParentId);
        }

        return queryWrapper;
    }

    /**
     * 查询组织树结构
     * <p>根据查询条件获取所有组织数据，然后组装成树形结构返回</p>
     *
     * @param query 查询条件
     * @return 树形组织列表，根节点 parentId 为 null 或 0
     */
    @Override
    public List<OrgVO> treeList(OrgQuery query) {
        List<OrgVO> allList = this.list(query);
        return buildTree(allList);
    }

    /**
     * 将平铺的组织列表组装成树形结构
     * <p>按照 parentId 分组，为每个节点设置子节点列表，最后返回根节点列表</p>
     *
     * @param allList 平铺的组织列表
     * @return 树形组织列表
     */
    private List<OrgVO> buildTree(List<OrgVO> allList) {
        // 先按照 父ID 分组
        Map<Long, List<OrgVO>> parentGroup = allList.stream()
                .filter(vo -> vo.getParentId() != null)
                .collect(Collectors.groupingBy(OrgVO::getParentId));

        allList.forEach(vo -> vo.setChildren(parentGroup.getOrDefault(vo.getId(), new ArrayList<>())));

        return allList.stream()
                .filter(vo -> vo.getParentId() == null || vo.getParentId() == 0L)
                .collect(Collectors.toList());
    }

    /**
     * 根据父ID查询所有子机构（递归）
     * <p>先查询直接子级，再递归查询所有后代节点，返回完整子树的平铺列表</p>
     *
     * @param parentId 父机构ID
     * @return 所有子机构列表（不含父节点自身）
     */
    @Override
    public List<OrgVO> listChildrenByParentId(Long parentId) {
        OrgQuery query = new OrgQuery();
        query.setParentId(parentId);
        List<OrgVO> childrenList = this.list(query);
        return childrenList;
    }

    /**
     * 根据 path 查询所有子孙机构（不包括自身）
     * @param path 节点 path
     * @return
     */
    @Override
    public List<Org> listDescendantsByPath(String path) {
        LambdaQueryWrapper<Org> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.likeRight(Org::getPath, path + "/");
        List<Org> children = this.list(queryWrapper);
        return children;
    }

    /**
     * 生成层级路径
     * @param parentId 父节点ID
     * @param currentId 当前节点ID
     * @return 层级路径
     */
    private String generatePath(Long parentId, Long currentId) {
        if (parentId == null || parentId == 0L) {
            // 根节点，path 为自己的 id
            return String.valueOf(currentId);
        }

        // 查询父节点的 path
        Org parent = getById(parentId);
        if (parent == null || StrUtil.isBlank(parent.getPath())) {
            return String.valueOf(currentId);
        }

        // 父节点的 path + "/" + 自己的 id
        return parent.getPath() + "/" + currentId;
    }

    /**
     * 更新节点及其所有子孙节点的 path
     * @param orgId 当前节点ID
     * @param newParentId 新的父节点ID
     */
    private void updatePathAndChildren(Long orgId, Long newParentId) {
        // 生成新的 path
        String newPath = generatePath(newParentId, orgId);

        // 查询当前节点的旧 path
        Org currentOrg = getById(orgId);
        if (currentOrg == null) {
            return;
        }
        String oldPath = currentOrg.getPath();

        // 更新当前节点的 path
        LambdaUpdateWrapper<Org> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Org::getId, orgId);
        updateWrapper.set(Org::getPath, newPath);
        this.update(updateWrapper);

        // 如果旧 path 存在，更新所有子孙节点的 path
        if (StrUtil.isNotBlank(oldPath)) {
            // 查询所有子孙节点（path 以旧 path 开头）
            LambdaQueryWrapper<Org> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.likeRight(Org::getPath, oldPath + "/");
            queryWrapper.ne(Org::getId, orgId);
            List<Org> children = this.list(queryWrapper);

            if (CollectionUtil.isNotEmpty(children)) {
                // 批量更新子孙节点的 path
                for (Org child : children) {
                    String childOldPath = child.getPath();
                    // 替换旧的前缀为新的前缀
                    String childNewPath = childOldPath.replaceFirst("^" + oldPath, newPath);

                    LambdaUpdateWrapper<Org> childUpdateWrapper = new LambdaUpdateWrapper<>();
                    childUpdateWrapper.eq(Org::getId, child.getId());
                    childUpdateWrapper.set(Org::getPath, childNewPath);
                    this.update(childUpdateWrapper);
                }
            }
        }
    }

}
