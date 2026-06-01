package com.ash.common.mybatis.enums;

import lombok.Getter;

/**
 * 数据权限连接符
 * @author wuzw
 * @since 2025/10/20
 */
@Getter
public enum DataSqlJoin {
    
    AND("AND"),
    
    OR("OR");
    
    private final String value;
    
    DataSqlJoin(String value) {
        this.value = value;
    }
}
