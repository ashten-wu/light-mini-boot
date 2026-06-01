package com.ash.system.service;

import com.ash.system.entity.OrgRouter;
import com.ash.common.mybatis.service.BaseService;
import com.ash.system.pojo.dto.OrgRouterDTO;
import com.ash.system.pojo.query.OrgRouterQuery;
import com.ash.system.pojo.vo.OrgRouterVO;
import com.ash.system.pojo.vo.UserVO;

import java.util.List;
import java.util.Map;

/**
* 组织-负责人关联关系表 服务类
*/
public interface OrgRouterService extends BaseService<OrgRouter, OrgRouterDTO, OrgRouterVO, OrgRouterQuery> {

    /**
     * 给某个组织添加负责人关联关系
     * @param orgId 组织ID
     * @param routerUserIds 负责人ID集合
     */
    void addRelationForOrg(Long orgId, List<Long> routerUserIds);

    /**
     * 删除组织所有的负责人关联关系
     * @param orgId 组织ID
     */
    void deleteByOrgId(Long orgId);

    /**
     * 批量删除组织所有的负责人关联关系
     * @param orgIds 组织ID列表
     */
    void deleteByOrgIds(List<Long> orgIds);

    /**
     * 更新组织的负责人关联关系
     * @param orgId 组织ID
     * @param routerUserIds 负责人ID集合
     */
    void updateForOrg(Long orgId, List<Long> routerUserIds);

    /**
     * 获取组织关联的负责人ID列表
     * @param orgId 组织ID
     * @return 负责人ID列表
     */
    List<Long> listRouterUserIdsByOrgId(Long orgId);

    /**
     * 获取组织关联的负责人列表
     * @param orgId 组织ID
     * @return 负责人列表
     */
    List<UserVO> listRouterUsersByOrgId(Long orgId);

    /**
     * 批量获取组织关联的负责人ID列表
     * @param orgIds 组织ID列表
     * @return 组织ID -> 负责人ID列表的映射
     */
    Map<Long, List<Long>> listRouterUserIdsByOrgIds(List<Long> orgIds);

    /**
     * 批量获取组织关联的负责人列表
     * @param orgIds 组织ID列表
     * @return 组织ID -> 负责人列表的映射
     */
    Map<Long, List<UserVO>> listRouterUsersByOrgIds(List<Long> orgIds);
}
