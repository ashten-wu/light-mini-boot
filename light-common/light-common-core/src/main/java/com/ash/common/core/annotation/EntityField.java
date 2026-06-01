package com.ash.common.core.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 实体字段注解
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Documented
public @interface EntityField {

    /**
     * 该字段是否允许新增
     */
    boolean addAble() default true;

    /**
     * 该字段是否允许修改
     */
    boolean updateAble() default true;

    /**
     * 该字段新增时是否必填
     */
    boolean addRequired() default false;

    /**
     * 该字段更新时是否必填
     */
    boolean updateRequired() default false;


}
