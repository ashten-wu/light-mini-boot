package com.ash.common.mybatis.service;

import com.ash.common.core.domain.dto.BaseDTO;
import com.ash.common.core.domain.vo.BaseVO;
import com.ash.common.mybatis.entity.BaseEntity;
import com.ash.common.mybatis.handler.BaseQueryHandler;
import com.ash.common.mybatis.page.PageData;
import com.ash.common.mybatis.page.PageQuery;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.Serializable;
import java.util.List;

/**
 * 基础的服务接口
 * @author : whz
 * @date : 2023/5/22 16:27
 */
public interface BaseService<T extends BaseEntity, D extends BaseDTO, V extends BaseVO,
        Q extends PageQuery> extends IService<T> {

    /**
     * 插入
     * @param dto 传输对象
     */
    V add(D dto);

    /**
     * 添加时根据dto处理得到entity
     * @param dto 传输对象
     */
    T dtoToEntityForAdd(D dto);

    /**
     * 更新
     * @param dto 传输对象
     */
    V updateById(D dto);

    /**
     * 更新时根据dto处理得到entity
     * @param entity 根据id从数据库查到的记录
     * @param dto 传输对象
     */
    T dtoToEntityForUpdate(T entity, D dto);

    /**
     * 根据ID查询
     * @param id 主键ID
     */
    @Override
    T getById(Serializable id);

    /**
     * 根据ID查询并使用查询后置处理器处理
     * @param id 主键ID
     * @param queryHandlerClass 后置处理器
     */
    V getById(Serializable id, Class<? extends BaseQueryHandler<T, V>> queryHandlerClass);

    /**
     * 根据实体ID删除
     * @param entity 实体
     */
    @Override
    boolean removeById(T entity);

    /**
     * 根据ID删除
     * @param id 主键ID
     */
    @Override
    boolean removeById(Serializable id);

    /**
     * 插入后置方法
     * @param entity 实体
     * @param dto 传输对象
     */
    void afterAddHandler(T entity, D dto);

    /**
     * 更新后置方法
     * @param rawEntity 原始实体
     * @param newEntity 新的实体
     * @param dto 传输对象
     */
    void afterUpdateHandler(T rawEntity, T newEntity, D dto);

    /**
     * 查询后置方法
     * @param entity 实体
     */
    V afterQueryHandler(T entity);

    /**
     * 查询后置方法
     * @param entity 实体
     * @param queryHandlerClass 处理器类
     */
    V afterQueryHandler(T entity, Class<? extends BaseQueryHandler<T, V>> queryHandlerClass);

    /**
     * 实体list查询后置方法
     * @param list 实体list
     */
    List<V> afterQueryHandler(List<T> list);

    /**
     * 实体list查询后置方法
     * @param list 实体list
     * @param queryHandlerClass 处理器类
     */
    List<V> afterQueryHandler(List<T> list, Class<? extends BaseQueryHandler<T, V>> queryHandlerClass);

    /**
     * 删除后置方法
     * @param entity 被删除的实体
     */
    void afterDeleteHandler(T entity);

    /**
     * 是否存在ID记录
     * @param id 主键ID
     */
    boolean isExist(Long id);

    /**
     * 插入、更新前置方法，优先级大于beforeAddHandler和beforeUpdateHandler
     * @param dto 传输对象
     */
    D beforeAddOrUpdateHandler(D dto);

    /**
     * 插入前置方法
     * @param dto 传输对象
     */
    D beforeAddHandler(D dto);

    /**
     * 更新前置方法
     * @param dto 传输对象
     */
    D beforeUpdateHandler(D dto);

    /**
     * 分页查询
     * @param query 查询参数
     */
    PageData<V> page(Q query);

    /**
     * 分页查询
     * @param query 分页参数
     * @param queryHandlerClass 查询后置处理器类
     */
    PageData<V> page(Q query, Class<? extends BaseQueryHandler<T, V>> queryHandlerClass);

    /**
     * 列表查询
     * @param query 查询参数
     */
    List<V> list(Q query);

    /**
     * 列表查询
     * @param query 查询参数
     * @param queryHandlerClass 查询后置处理器类
     */
    List<V> list(Q query, Class<? extends BaseQueryHandler<T, V>> queryHandlerClass);

    /**
     * 根据查询参数返回QueryWrapper
     * @param query 查询参数
     * @param queryWrapper QueryWrapper
     */
    QueryWrapper<T> handleQueryWrapper(Q query, QueryWrapper<T> queryWrapper);

    /**
     * 根据查询参数返回QueryWrapper
     * @param query 查询参数
     */
    QueryWrapper<T> handleQueryWrapper(Q query);

    /**
     * 删除前置方法
     * @param entity 被删除的实体
     */
    void beforeDeleteHandler(T entity);
}
