package com.ash.common.mybatis.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.annotation.Query;
import com.ash.common.core.domain.dto.BaseDTO;
import com.ash.common.core.domain.vo.BaseVO;
import com.ash.common.core.util.CommonUtil;
import com.ash.common.core.util.ThenerUtil;
import com.ash.common.mybatis.entity.BaseEntity;
import com.ash.common.mybatis.handler.BaseQueryHandler;
import com.ash.common.mybatis.page.PageData;
import com.ash.common.mybatis.page.PageQuery;
import com.ash.common.mybatis.service.BaseService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ReflectionKit;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 服务类基础实现
 */
public abstract class BaseServiceImpl<M extends BaseMapper<T>, T extends BaseEntity, D extends BaseDTO,
        V extends BaseVO, Q extends PageQuery> extends ServiceImpl<M, T> implements BaseService<T, D, V, Q> {

    @Autowired
    private ApplicationContext context;
    
    /**
     * 实体类的 Class 对象
     */
    private final Class<T> currentEntityClass =
            (Class<T>) ReflectionKit.getSuperClassGenericType(this.getClass(), BaseServiceImpl.class, 1);
    
    /**
     * DTO 的 Class 对象
     */
    private final Class<D> currentDtoClass =
            (Class<D>) ReflectionKit.getSuperClassGenericType(this.getClass(), BaseServiceImpl.class, 2);
    
    /**
     * VO 的 Class 对象
     */
    private final Class<V> currentVoClass =
            (Class<V>) ReflectionKit.getSuperClassGenericType(this.getClass(), BaseServiceImpl.class, 3);
    
    /**
     * Query 的 Class 对象
     */
    private final Class<Q> currentQueryClass =
            (Class<Q>) ReflectionKit.getSuperClassGenericType(this.getClass(), BaseServiceImpl.class, 4);

    private final Field[] currentEntityFields = CommonUtil.getAllFieldsIncludingParents(currentEntityClass);

    private final Field[] currentDtoFields = CommonUtil.getAllFieldsIncludingParents(currentDtoClass);

    private final String[] insertIgnoreField = initInsertIgnoreField();

    private final String[] updateIgnoreField = initUpdateIgnoreField();

    private final List<Field> currentQueryFields =
            Arrays.stream(CommonUtil.getAllFieldsIncludingParents(currentQueryClass))
                    .filter(f -> !Modifier.isStatic(f.getModifiers())).collect(Collectors.toList());

    private final Map<String, Query> queryFieldMap = initQueryFieldMap();
    
    /**
     * 添加
     * @param dto 传输对象
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public V add(D dto) {
        try {
            dto = beforeAddOrUpdateHandler(dto);
            dto = beforeAddHandler(dto);
            
            T entity = dtoToEntityForAdd(dto);

            boolean save = save(entity);
            if (!save) {
                throw new RuntimeException("操作失败");
            }
            afterAddHandler(entity, dto);

            V vo = currentVoClass.getDeclaredConstructor().newInstance();
            BeanUtil.copyProperties(entity, vo);
            return vo;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        }
    }
    
    /**
     * 新增时，DTO 转换为实体类
     * @param dto 传输对象
     * @return
     */
    @Override
    public T dtoToEntityForAdd(D dto) {
        try {
            return BeanUtil.copyProperties(dto, currentEntityClass, insertIgnoreField);
        }catch (Exception e) {
            throw new RuntimeException("拷贝属性异常");
        }
    }
    
    /**
     * 更新
     * @param dto 传输对象
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public V updateById(D dto) {
        dto = beforeAddOrUpdateHandler(dto);
        dto = beforeUpdateHandler(dto);

        Long id = dto.getId();
        T entity = getById(id);
        if (entity == null) {
            throw new RuntimeException(StrUtil.format("【{}】不存在", id));
        }

        // 使用Jackson序列化进行深拷贝
        ObjectMapper objectMapper = new ObjectMapper();

        T rawEntity = null;
        try {
            rawEntity = objectMapper.readValue(objectMapper.writeValueAsString(entity), currentEntityClass);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("深拷贝异常：" + e);
        }

        // BeanUtil.copyProperties(dto, entity, updateIgnoreField);
        entity = dtoToEntityForUpdate(entity, dto);

        boolean b = super.updateById(entity);
        if (!b) {
            throw new RuntimeException("操作失败");
        }

        afterUpdateHandler(rawEntity, entity, dto);

        V vo = null;
        try {
            vo = currentVoClass.getDeclaredConstructor().newInstance();
            BeanUtil.copyProperties(entity, vo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return vo;
    }
    
    /**
     * 更新时，DTO 转换为实体类
     * @param entity 根据id从数据库查到的记录
     * @param dto 传输对象
     * @return
     */
    @Override
    public T dtoToEntityForUpdate(T entity, D dto) {
        try {
            BeanUtil.copyProperties(dto, entity, updateIgnoreField);
            return entity;
        }catch (Exception e) {
            throw new RuntimeException("拷贝属性异常");
        }
    }
    
    /**
     * 根据主键ID获取实体对象
     * @param id 主键ID
     * @return
     */
    @Override
    public T getById(Serializable id) {
        if (Objects.isNull(id)) {
            throw new RuntimeException("id不能为空");
        }
        return super.getById(id);
    }
    
    /**
     * 根据主键ID获取实体对象（可通过查询处理器自定义查询后处理）
     * @param id 主键ID
     * @param queryHandlerClass 后置处理器
     * @return
     */
    @Override
    public V getById(Serializable id, Class<? extends BaseQueryHandler<T, V>> queryHandlerClass) {
        T entity = getById(id);
        if (Objects.isNull(entity)) {
            return null;
        }
        return afterQueryHandler(entity, queryHandlerClass);
    }
    
    /**
     * 删除实体
     * @param entity
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeById(T entity) {
        return removeById(entity.getId());
    }
    
    /**
     * 根据主键ID删除
     * @param id 主键ID
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeById(Serializable id) {
        if (Objects.isNull(id)) {
            throw new RuntimeException("id不能为空");
        }

        T entity = getById(id);

        if (Objects.isNull(entity)) {
            throw new RuntimeException("记录不存在，删除失败");
        }

        beforeDeleteHandler(entity);

        boolean b = SqlHelper.retBool(getBaseMapper().deleteById(id));

        if (b) {
            afterDeleteHandler(entity);
        }
        return b;
    }
    
    /**
     * 新增后置函数
     * @param entity 实体
     * @param dto 传输对象
     */
    @Override
    public void afterAddHandler(T entity, D dto) {

    }
    
    /**
     * 更新后置函数
     * @param rawEntity 原始实体
     * @param newEntity 新的实体
     * @param dto 传输对象
     */
    @Override
    public void afterUpdateHandler(T rawEntity, T newEntity, D dto) {

    }
    
    /**
     * 查询后置函数（处理单个）
     * @param entity 实体
     * @return
     */
    @Override
    public V afterQueryHandler(T entity) {
        return afterQueryHandler(entity, null);
    }
    
    /**
     * 查询后置函数，可通过自定义查询处理器处理（处理单个）
     * @param entity 实体
     * @param queryHandlerClass 处理器类
     * @return
     */
    @Override
    public V afterQueryHandler(T entity, Class<? extends BaseQueryHandler<T, V>> queryHandlerClass) {
        try {
            if (queryHandlerClass == null) {
                return BeanUtil.copyProperties(entity, currentVoClass);
            }

            BaseQueryHandler<T, V> queryHandler;
            try {
                queryHandler = context.getBean(queryHandlerClass);
            } catch (NoSuchBeanDefinitionException ignored) {
                queryHandler = queryHandlerClass.getDeclaredConstructor().newInstance();
            }
            return queryHandler.process(entity);
        } catch (ReflectiveOperationException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 查询后置函数（处理列表）
     * @param list 实体list
     * @return
     */
    @Override
    public List<V> afterQueryHandler(List<T> list) {
        return afterQueryHandler(list, null);
    }
    
    /**
     * 查询后置函数，可通过自定义查询处理器处理（处理列表）
     * @param list 实体list
     * @param queryHandlerClass 处理器类
     * @return
     */
    @Override
    public List<V> afterQueryHandler(List<T> list, Class<? extends BaseQueryHandler<T, V>> queryHandlerClass) {
        // 当处理器为空，
        if (queryHandlerClass == null) {
            if (CollectionUtil.isEmpty(list)) {
                return Collections.emptyList();
            }

            List<V> dList = new ArrayList<>();
            for (T entity : list) {
                dList.add(afterQueryHandler(entity));
            }

            return dList;
        }

        try {
            // 当处理器不为空
            BaseQueryHandler<T, V> queryHandler;
            try {
                queryHandler = context.getBean(queryHandlerClass);
            } catch (Exception ignored) {
                queryHandler = queryHandlerClass.getDeclaredConstructor().newInstance();
            }
            return queryHandler.process(list);

        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 删除后置函数
     * @param entity 被删除的实体
     */
    @Override
    public void afterDeleteHandler(T entity) {

    }
    
    /**
     * 是否存在ID记录
     * @param id 主键ID
     * @return
     */
    @Override
    public boolean isExist(Long id) {
        if (Objects.isNull(id))
            throw new RuntimeException("id 为空");

        long count = count(new QueryWrapper<T>().eq("id", id));
        return count > 0;
    }
    
    /**
     * 插入、更新前置方法，优先级大于beforeAddHandler和beforeUpdateHandler
     * @param dto 传输对象
     * @return
     */
    @Override
    public D beforeAddOrUpdateHandler(D dto) {
        return dto;
    }
    
    /**
     * 新增前置函数
     * @param dto 传输对象
     * @return
     */
    @Override
    public D beforeAddHandler(D dto) {
        return dto;
    }
    
    /**
     * 更新前置函数
     * @param dto 传输对象
     * @return
     */
    @Override
    public D beforeUpdateHandler(D dto) {
        return dto;
    }
    
    /**
     * 删除前置函数
     * @param entity 被删除的实体
     */
    @Override
    public void beforeDeleteHandler(T entity) {
    
    }
    
    /**
     * 分页查询
     * @param query 查询参数
     * @return
     */
    @Override
    public PageData<V> page(Q query) {
        return page(query, null);
    }
    
    /**
     * 分页查询（支持自定义查询处理器来后置处理查询结果）
     * @param query 分页参数
     * @param queryHandlerClass 查询后置处理器类
     * @return
     */
    @Override
    public PageData<V> page(Q query, Class<? extends BaseQueryHandler<T, V>> queryHandlerClass) {
        QueryWrapper<T> queryWrapper = handleQueryWrapper(query);

        IPage<T> page = new Page<>(query.getCurPage(), query.getPageSize());

        page(page, queryWrapper);

        if (page.getRecords().isEmpty()) {
            return PageData.data(Collections.emptyList(), page.getTotal(), page.getPages());
        }

        List<V> dList = afterQueryHandler(page.getRecords(), queryHandlerClass);

        return PageData.data(dList, page.getTotal(), page.getPages());
    }
    
    /**
     * 列表查询
     * @param query 查询参数
     * @return
     */
    @Override
    public List<V> list(Q query) {
        QueryWrapper<T> queryWrapper = handleQueryWrapper(query);
        return afterQueryHandler(list(queryWrapper));
    }
    
    /**
     * 列表查询（支持自定义查询处理器来后置处理查询结果）
     * @param query 查询参数
     * @param queryHandlerClass 查询后置处理器类
     * @return
     */
    @Override
    public List<V> list(Q query, Class<? extends BaseQueryHandler<T, V>> queryHandlerClass) {
        QueryWrapper<T> queryWrapper = handleQueryWrapper(query);
        if (list(queryWrapper).isEmpty()) {
            return Collections.emptyList();
        }
        return afterQueryHandler(list(queryWrapper), queryHandlerClass);
    }
    
    /**
     * 处理查询条件（构建查询条件）
     * @param query 查询参数
     * @param queryWrapper QueryWrapper
     * @return
     */
    @Override
    public QueryWrapper<T> handleQueryWrapper(Q query, QueryWrapper<T> queryWrapper) {
        try {
            if (Objects.isNull(queryWrapper)) {
                queryWrapper = new QueryWrapper<>();
            }

            Map<String, Field[]> betweenFieldMap = new HashMap<>();

            // 遍历所有字段
            for (Field field : currentQueryFields) {
                field.setAccessible(true);
                Object value = field.get(query);

                // 判断该属性是否存在值
                if (Objects.isNull(value) || String.valueOf(value).equals("null") || value.equals("")) {
                    continue;
                }

                // 是否存在注解 @Query，不存在跳过
                Query queryAnnotation = queryFieldMap.get(field.getName());
                if (queryAnnotation == null) {
                    continue;
                }

                // 列名
                String columnName = StrUtil.isBlank(queryAnnotation.column()) ? StrUtil.toUnderlineCase(field.getName())
                        : queryAnnotation.column();

                switch (queryAnnotation.expression()) {
                    case EQ:
                        queryWrapper.eq(columnName, handleQueryFieldValue(value));
                        break;
                    case NE:
                        queryWrapper.ne(columnName, handleQueryFieldValue(value));
                        break;
                    case LIKE:
                        queryWrapper.like(columnName, handleQueryFieldValue(value));
                        break;
                    case RIGHT_LIKE:
                        queryWrapper.likeRight(columnName, handleQueryFieldValue(value));
                        break;
                    case LEFT_LIKE:
                        queryWrapper.likeLeft(columnName, handleQueryFieldValue(value));
                        break;
                    case GT:
                        queryWrapper.gt(columnName, value);
                        break;
                    case GE:
                        queryWrapper.ge(columnName, value);
                        break;
                    case LE:
                        queryWrapper.le(columnName, value);
                        break;
                    case LT:
                        queryWrapper.lt(columnName, value);
                        break;
                    case IN:
                        if (value.getClass().isArray()) {
                            Object[] array = object2Array(value);
                            if (array.length != 0) {
                                queryWrapper.in(columnName, array);
                            }
                        } else if (value instanceof Collection) {
                            Collection<?> collection = (Collection<?>) value;
                            if (!collection.isEmpty()) {
                                queryWrapper.in(columnName, collection);
                            }
                        } else {
                            queryWrapper.in(columnName, value);
                        }
                        break;
                    case NOT_IN:
                        if (value.getClass().isArray()) {
                            Object[] array = object2Array(value);
                            if (array.length != 0) {
                                queryWrapper.notIn(columnName, array);
                            }
                        } else if (value instanceof Collection) {
                            Collection<?> collection = (Collection<?>) value;
                            if (!collection.isEmpty()) {
                                queryWrapper.notIn(columnName, collection);
                            }
                        } else {
                            queryWrapper.notIn(columnName, value);
                        }
                        break;
                    case IS_NULL:
                        queryWrapper.isNull(columnName);
                        break;
                    case NOT_NULL:
                        queryWrapper.isNotNull(columnName);
                        break;
                    case BETWEEN:
                        // 将需要范围查询的字段存入 Map
                        betweenFieldMap.putIfAbsent(columnName, new Field[2]);
                        Field[] tempList = betweenFieldMap.get(columnName);
                        tempList[tempList[0] == null ? 0 : 1] = field;
                        break;
                }
            }

            // 做范围查询的处理
            handleBetween(queryWrapper, betweenFieldMap, query);

            return queryWrapper;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        }
    }
    
    /**
     * 获取到字段对象的值
     * @param value
     * @return
     */
    private Object handleQueryFieldValue(Object value) {
        return value instanceof String ? ((String) value).trim() : value;
    }
    
    /**
     * 转换为对象数组
     * @param value
     * @return
     */
    private Object[] object2Array(Object value) {
        Object[] array;
        Class<?> componentType = value.getClass().getComponentType();
        if (componentType.isPrimitive()) {
            int length = Array.getLength(value);
            array = new Object[length];
            for (int i = 0; i < length; i++) {
                array[i] = Array.get(value, i);
            }
        } else {
            array = (Object[]) value;
        }
        return array;
    }
    
    /**
     * 构建查询条件
     * @param query 查询参数
     * @return
     */
    @Override
    public QueryWrapper<T> handleQueryWrapper(Q query) {
        return handleQueryWrapper(query, null);
    }
    
    /**
     * 处理范围查询的条件
     * @param queryWrapper
     * @param betweenFieldMap 需要范围查询的字段
     * @param query
     * @throws IllegalAccessException
     */
    private void handleBetween(QueryWrapper<T> queryWrapper, Map<String, Field[]> betweenFieldMap, Q query)
            throws IllegalAccessException {
        Set<String> keySet = betweenFieldMap.keySet();
        for (String columnName : keySet) {
            // 已在编译时做了相关校验，在此无须做重复且耗时的校验
            Field[] itemFieldList = betweenFieldMap.get(columnName);
            if (itemFieldList.length != 2) {
                throw new IllegalArgumentException("查询参数数量对应异常");
            }

            Field field1 = itemFieldList[0];
            Field field2 = itemFieldList[1];

            if (Objects.isNull(field1) || Objects.isNull(field2)) {
                continue;
            }

            if (field1.get(query) instanceof Date || field1.get(query) instanceof LocalDateTime || field1.get(query) instanceof LocalDate) {
                if (ThenerUtil.compareFields(field1, field2, query)) {
                    queryWrapper.apply("date_format(" + columnName + ",'%y%m%d') >= date_format({0},'%y%m%d')",
                            field1.get(query));
                    queryWrapper.apply("date_format(" + columnName + ",'%y%m%d') <= date_format({0},'%y%m%d')",
                            field2.get(query));
                } else {
                    queryWrapper.apply("date_format(" + columnName + ",'%y%m%d') <= date_format({0},'%y%m%d')",
                            field1.get(query));
                    queryWrapper.apply("date_format(" + columnName + ",'%y%m%d') >= date_format({0},'%y%m%d')",
                            field2.get(query));
                }
            } else {
                // 其他类型，数字、字符等等实现了Comparable接口的类型
                if (!ThenerUtil.compareFields(field1, field2, query)) {
                    queryWrapper.between(columnName, field1.get(query), field2.get(query));
                } else {
                    queryWrapper.between(columnName, field2.get(query), field1.get(query));
                }
            }

        }
    }
    
    /**
     * 初始化插入字段
     * @return
     */
    private String[] initInsertIgnoreField() {
        List<String> list = new ArrayList<>();

        // 遍历含有 @EntityField 注解的字段，如果该字段的 addAble 属性为 false，则添加到 list 中
        for (Field field : currentDtoFields) {
            EntityField webFieldAnnotation = field.getAnnotation(EntityField.class);
            if (webFieldAnnotation == null || !webFieldAnnotation.addAble()) {
                list.add(field.getName());
            }
        }
        return list.toArray(new String[0]);
    }
    
    /**
     * 初始化更新字段
     * @return
     */
    private String[] initUpdateIgnoreField() {
        List<String> list = new ArrayList<>();

        // 遍历含有 @EntityField 注解的字段，如果该字段的 updateAble 属性为 false，则添加到 list 中
        for (Field field : currentDtoFields) {
            EntityField webFieldAnnotation = field.getAnnotation(EntityField.class);
            if (webFieldAnnotation == null || !webFieldAnnotation.updateAble()) {
                list.add(field.getName());
            }
        }
        return list.toArray(new String[0]);
    }
    
    /**
     * 初始化查询字段
     * @return
     */
    private Map<String, Query> initQueryFieldMap() {
        Map<String, Query> map = new HashMap<>();
        
        // 遍历含有 @Query 注解的字段，将字段名与注解关联起来
        for (Field item : currentQueryFields) {
            Query annotation = item.getDeclaredAnnotation(Query.class);
            map.put(item.getName(), annotation);
        }
        return map;
    }
    
}
