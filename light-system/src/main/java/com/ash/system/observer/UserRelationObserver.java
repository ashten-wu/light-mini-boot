package com.ash.system.observer;

/**
 * 与用户表的关联关系观察者接口
 * <p>与用户表进行关联的关系表的 service 都要实现这个接口</p>
 * <P>利用观察者模式删除关联关系</P>
 */
public interface UserRelationObserver {

    /**
     * 根据用户ID删除与用户表的关联关系
     * @param userId 用户ID
     */
    void deleteByUserId(Long userId);
}
