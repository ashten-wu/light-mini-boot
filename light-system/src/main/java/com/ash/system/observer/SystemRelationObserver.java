package com.ash.system.observer;

/**
 * 与系统关系关联的观察者接口
 * <p>会与系统表进行关联的关系表的 service 都实现这个接口</p>
 * <P>利用观察者模式删除关联关系</P>
 */
public interface SystemRelationObserver {

    /**
     * 根据系统ID删除与系统关联的关系
     * @param systemId 系统ID
     */
    void deleteBySystemId(Long systemId);
}
