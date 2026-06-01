package com.ash.system.util;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.extra.spring.SpringUtil;
import com.ash.system.service.DictService;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 字典工具类
 */
@Slf4j
public class DictUtil {

    private final static DictService dictService = SpringUtil.getBean(DictService.class);

    private DictUtil() {}

    public static boolean isValid(@NotBlank String dictCode, @NotNull Object dictValue) {
        Assert.notBlank(dictCode,"字典编码不能为空");
        Assert.notNull(dictValue,"字典值不能为空");

        List<String> values = dictService.findValuesByDictCode(dictCode);
        if (CollectionUtil.isEmpty(values)) {
            return false;
        }

        return values.contains(dictValue.toString());
    }
}
