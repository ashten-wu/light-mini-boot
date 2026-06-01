package com.ash.system.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ash.common.core.exception.TipException;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.ash.system.entity.System;
import com.ash.system.mapper.SystemMapper;
import com.ash.system.observer.SystemRelationObserver;
import com.ash.system.pojo.dto.SystemDTO;
import com.ash.system.pojo.query.SystemQuery;
import com.ash.system.pojo.vo.SystemVO;
import com.ash.system.service.SystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
* 系统信息表 服务实现类
*/
@Service
public class SystemServiceImpl extends BaseServiceImpl<SystemMapper, System, SystemDTO, SystemVO, SystemQuery> implements SystemService {

    @Autowired(required = false)
    private List<SystemRelationObserver> systemRelationObservers;

    /**
     * 新增前处理
     * @param dto 传输对象
     * @return
     */
    @Override
    public SystemDTO beforeAddHandler(SystemDTO dto) {
        String code = dto.getCode();
        if(StrUtil.isNotBlank(code)) {
            System system = this.getByCode(code);
            if(system != null) {
                throw new TipException("系统编码已存在，请重新填写");
            }
        }

        return dto;
    }

    /**
     * 更新前处理
     * @param dto 传输对象
     * @return
     */
    @Override
    public SystemDTO beforeUpdateHandler(SystemDTO dto) {
        Long id = dto.getId();
        System system = getById(id);

        if(ObjectUtil.isNull(system)) {
            throw new RuntimeException("系统不存在");
        }

        String code = dto.getCode();
        if(StrUtil.isNotBlank(code)) {
            String oldCode = system.getCode();
            if(!StrUtil.equals(oldCode, code)) {
                System one = this.getByCode(code);
                if(one != null) {
                    throw new TipException("系统编码已存在，请重新填写");
                }
            }
        }

        return dto;
    }

    /**
     * 删除后置处理事件
     * @param entity 被删除的实体
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void afterDeleteHandler(System entity) {
        // 删除所有与系统的关联关系
        // 注：之后如果还有其他表与系统表有关联关系，其关联关系表 service 需要实现 SystemRelationObserver
        if (CollectionUtil.isNotEmpty(systemRelationObservers)) {
            for (SystemRelationObserver observer : systemRelationObservers) {
                observer.deleteBySystemId(entity.getId());
            }
        }
    }

    /**
     * 根据系统编码获取系统
     * @param code 系统编码
     * @return
     */
    @Override
    public System getByCode(String code) {
        LambdaQueryWrapper<System> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(System::getCode, code);
        return getOne(queryWrapper, false);
    }
}
