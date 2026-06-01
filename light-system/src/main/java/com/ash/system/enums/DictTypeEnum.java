package com.ash.system.enums;

import lombok.Getter;

/**
 * 字典类型枚举
 */
@Getter
public enum DictTypeEnum {

    LIST(0, "列表"),
    TREE(1, "树")
    ;

    private final Integer value;

    private final String label;

    DictTypeEnum(Integer value, String label) {
        this.value = value;
        this.label = label;
    }
}
