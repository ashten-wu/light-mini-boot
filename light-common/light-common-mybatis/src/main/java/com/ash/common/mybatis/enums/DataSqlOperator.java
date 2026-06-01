package com.ash.common.mybatis.enums;

import lombok.Getter;

/**
 * 数据权限条件操作符
 * @author wuzw
 * @since 2025/10/20
 */
@Getter
public enum DataSqlOperator {
    
    EQUAL("="),
    
    NOT_EQUAL("!="),
    
    GREATER_THAN(">"),
    
    LESS_THAN("<"),
    
    GREATER_THAN_OR_EQUAL(">="),
    
    LESS_THAN_OR_EQUAL("<="),
    
    LIKE("LIKE"),
    
    NOT_LIKE("NOT LIKE"),
    
    ;
    
    private final String value;
    
    DataSqlOperator(String value) {
        this.value = value;
    }
}
