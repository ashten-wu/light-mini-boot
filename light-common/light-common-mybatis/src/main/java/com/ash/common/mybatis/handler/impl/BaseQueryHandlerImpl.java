package com.ash.common.mybatis.handler.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ash.common.core.domain.vo.BaseVO;
import com.ash.common.mybatis.entity.BaseEntity;
import com.ash.common.mybatis.handler.BaseQueryHandler;
import com.baomidou.mybatisplus.core.toolkit.ReflectionKit;

import java.util.List;

/**
 * 查询处理器
 */
public abstract class BaseQueryHandlerImpl<T extends BaseEntity, V extends BaseVO> implements BaseQueryHandler<T, V> {

    private final Class<T> currentEntityClass =
            (Class<T>) ReflectionKit.getSuperClassGenericType(this.getClass(), BaseQueryHandlerImpl.class, 0);

    // 泛型中 vo 的 class 对象
    private final Class<V> currentVoClass =
            (Class<V>) ReflectionKit.getSuperClassGenericType(this.getClass(), BaseQueryHandlerImpl.class, 1);
    
    /**
     * 执行处理
     * 子类实现一些操作
     * @param entity
     * @return
     */
    @Override
    public V process(T entity) {
        return BeanUtil.copyProperties(entity, currentVoClass);
    }
    
    /**
     * 执行处理（多个实体类）
     * 子类实现一些操作
     * @param entityList
     * @return
     */
    @Override
    public List<V> process(List<T> entityList) {
        return BeanUtil.copyToList(entityList, currentVoClass);
    }
}
