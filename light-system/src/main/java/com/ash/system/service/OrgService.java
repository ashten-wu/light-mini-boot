package com.ash.system.service;

import com.ash.system.entity.Org;
import com.ash.common.mybatis.service.BaseService;
import com.ash.system.pojo.dto.OrgDTO;
import com.ash.system.pojo.query.OrgQuery;
import com.ash.system.pojo.vo.OrgVO;

import java.util.List;

/**
* 组织表 服务类
*/
public interface OrgService extends BaseService<Org, OrgDTO, OrgVO, OrgQuery> {

    /**
     * 查询组织树结构
     * @param query 查询条件
     * @return 树形组织列表
     */
    List<OrgVO> treeList(OrgQuery query);

    /**
     * 根据父ID查询所有子机构（递归）
     * @param parentId 父机构ID
     * @return 所有子机构列表（不含父节点自身）
     */
    List<OrgVO> listChildrenByParentId(Long parentId);

    /**
     * 根据 path 查询所有子孙机构
     * @param path 节点 path
     * @return 所有子机构列表（不含父节点自身）
     */
    List<Org> listDescendantsByPath(String path);

}
