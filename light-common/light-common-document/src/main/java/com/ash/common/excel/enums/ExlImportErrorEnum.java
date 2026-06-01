package com.ash.common.excel.enums;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;

@Getter
public enum ExlImportErrorEnum {

    FIELD_EMPTY(1, "数据为空"),
    DATA_ERROR(2, "数据有误"),
    INVALID_LENGTH(3, "长度非18位"),
    UNDERAGE(4, "年龄不满60岁"),
    VILLAGE_COMMUNITY_ERROR(5, "村/社区信息错误"),//村/社区信息错误，钦南区-沙埠镇下找不到对应村/社区:东南社区
    TOWNSHIP_ERROR(6, "乡镇信息错误"),//乡镇信息错误，450722下找不到对应乡镇:白石水
    SERVICE_AGENCY_ERROR(7, "所属服务机构不正确"),
    NOT_FOUND(8, "系统未找到对应类型"),
    ;
    private final Integer value;

    private final String label;

    ExlImportErrorEnum(Integer value, String label) {
        this.value = value;
        this.label = label;
    }

    public static Integer getValueByLabel(String label) {
        if (StrUtil.isBlank(label)) return null;
        for (ExlImportErrorEnum item : ExlImportErrorEnum.values()) {
            if (item.getLabel().equals(label)) {
                return item.getValue();
            }
        }
        return null;
    }

    /**
     * 根据value获取label
     *
     * @param value
     * @return
     */
    public static String getLabelByValue(Integer value) {
        if (value == null) return null;
        for (ExlImportErrorEnum item : ExlImportErrorEnum.values()) {
            if (item.getValue().equals(value)) {
                return item.getLabel();
            }
        }
        return null;
    }
}
