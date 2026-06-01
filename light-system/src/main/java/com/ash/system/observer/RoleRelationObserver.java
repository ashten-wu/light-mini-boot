package com.ash.system.observer;

import java.util.List;

/**
 * 与角色表的关联关系观察者接口
 * <p>与角色表进行关联的关系表的 service 都要实现这个接口</p>
 * <P>利用观察者模式删除关联关系</P>
 */
public interface RoleRelationObserver {

    /**
     * 根据角色ID删除与角色相关的关联关系
     * @param roleId 角色ID
     */
    void deleteByRoleId(Long roleId);

    /**
     * 根据多个角色ID批量删除与角色相关的关联关系
     * @param roleIds 角色ID集合
     */
    void deleteByRoleIds(List<Long> roleIds);
}
