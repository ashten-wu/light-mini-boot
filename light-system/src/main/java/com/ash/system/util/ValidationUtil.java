package com.ash.system.util;

import cn.hutool.core.collection.CollectionUtil;
import org.hibernate.validator.HibernateValidator;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 验证器
 */
public class ValidationUtil {

    private static final Validator validator = Validation
            .byProvider(HibernateValidator.class)
            .configure()
            //.failFast(true) // 开启快速失败模式，遇到第一个校验错误时立即返回
            .failFast(false)
            .buildValidatorFactory().getValidator();

    public static <T> List<String> validate(T dto,  Class<?>... groups) {
        Set<ConstraintViolation<T>> violations = validator.validate(dto, groups);
        if (CollectionUtil.isNotEmpty(violations)){
            return violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
