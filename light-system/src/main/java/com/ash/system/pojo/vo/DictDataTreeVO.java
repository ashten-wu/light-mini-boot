package com.ash.system.pojo.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 字典数据树
 */
@Setter
@Getter
public class DictDataTreeVO extends DictDataVO {

    /**
     * 子数据
     */
    private List<DictDataTreeVO> children;
}
