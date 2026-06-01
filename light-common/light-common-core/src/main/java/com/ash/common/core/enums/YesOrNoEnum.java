package com.ash.common.core.enums;

import lombok.Getter;

/**
 * 是否枚举
 * @author wuzw
 * @since 2025/2/25
 */
@Getter
public enum YesOrNoEnum {
    
    YES(1, "是"),
    NO(0, "否");
    ;
    
    private final Integer value;
    
    private final String label;
    
    YesOrNoEnum(Integer value, String label) {
        this.value = value;
        this.label = label;
    }
}
