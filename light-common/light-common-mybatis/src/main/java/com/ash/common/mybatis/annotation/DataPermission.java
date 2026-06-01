package com.ash.common.mybatis.annotation;

import com.ash.common.mybatis.enums.DataSqlJoin;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据权限注解
 * @author wuzw
 * @since 2025/10/20
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface DataPermission {
    
    /**
     * 数据权限字段信息
     * @return
     */
    DataColunm[] value();
    
    /**
     * 数据权限连接符，默认为 AND
     * @return
     */
    DataSqlJoin joinStr() default DataSqlJoin.AND;
    
    /**
     * 是否应用，默认为 true
     * @return
     */
    boolean enable() default true;
}
