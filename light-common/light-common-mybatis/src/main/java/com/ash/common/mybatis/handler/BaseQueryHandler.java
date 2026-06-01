package com.ash.common.mybatis.handler;

import com.ash.common.core.domain.vo.BaseVO;
import com.ash.common.mybatis.entity.BaseEntity;

import java.util.List;

/**
 * @author Create by whz at 2023/11/8
 */
public interface BaseQueryHandler<T extends BaseEntity, V extends BaseVO> {

    V process(T entity);

    List<V> process(List<T> entityList);

}
