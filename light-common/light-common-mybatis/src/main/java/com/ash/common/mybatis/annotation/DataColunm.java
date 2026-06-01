package com.ash.common.mybatis.annotation;

import com.ash.common.mybatis.enums.DataSqlOperator;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据权限字段信息
 * @author wuzw
 * @since 2025/10/20
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataColunm {
    
    /**
     * Java 字段名
     * @return
     */
    String field() default "deptId";
    
    /**
     * 数据库字段名
     * @return
     */
    String colunm() default "dept_id";
    
    /**
     * sql 符号，如：=、like、in，默认为 =
     * <p>
     *     不支持 in 查询
     * </p>
     * @return
     */
    DataSqlOperator operator() default DataSqlOperator.EQUAL;
}
