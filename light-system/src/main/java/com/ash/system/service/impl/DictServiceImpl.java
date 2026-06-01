package com.ash.system.service.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ash.common.core.exception.TipException;
import com.ash.common.mybatis.handler.BaseQueryHandler;
import com.ash.common.mybatis.page.PageData;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.ash.system.entity.Dict;
import com.ash.system.entity.DictData;
import com.ash.system.mapper.DictMapper;
import com.ash.system.pojo.dto.DictDTO;
import com.ash.system.pojo.query.DictQuery;
import com.ash.system.pojo.vo.DictVO;
import com.ash.system.service.DictDataService;
import com.ash.system.service.DictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 系统字典 服务实现类
 */
@Service
public class DictServiceImpl extends BaseServiceImpl<DictMapper, Dict, DictDTO, DictVO, DictQuery> implements DictService {

    @Autowired
    private DictDataService dictDataService;

    @Override
    public DictDTO beforeAddOrUpdateHandler(DictDTO dto) {
        if (existDictCode(dto.getId(), dto.getDictCode())) {
            throw new TipException("存在相同的字典编码");
        }
        return dto;
    }

    @Override
    public void afterDeleteHandler(Dict entity) {
        Long id = entity.getId();

        // 删除字典下的字典数据
        dictDataService.deleteByDictId(id);
    }

    @Override
    public boolean existDictCode(Long id, String dictCode) {
        LambdaQueryWrapper<Dict> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Dict::getDictCode, dictCode);
        queryWrapper.ne(id != null, Dict::getId, id);
        return count(queryWrapper) > 0;
    }

    @Override
    public Dict findByDictCode(String dictCode) {
        Assert.notBlank(dictCode, "dictCode不能为空");

        LambdaQueryWrapper<Dict> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Dict::getDictCode, dictCode);
        return getOne(queryWrapper);
    }

    @Override
    public List<String> findValuesByDictCode(String dictCode) {
        Assert.notBlank(dictCode, "dictCode不能为空");

        Dict dict = findByDictCode(dictCode);
        if (Objects.isNull(dict)) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<DictData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(DictData::getDictValue);
        queryWrapper.eq(DictData::getDictId, dict.getId());
        List<DictData> list = dictDataService.list(queryWrapper);

        return list.stream().map(DictData::getDictValue).collect(Collectors.toList());
    }

    @Override
    public String findDictLabel(String dictConstant, String dictValue) {
        Dict dict = findByDictCode(dictConstant);
        if (dict == null) {
            return "";
        }
        String label = dictDataService.findLabelByDictIdAndDictValue(dict.getId(), dictValue);
        return label == null ? "" : label;
    }

    @Override
    public PageData<DictVO> page(DictQuery query) {
        return super.page(query);
    }

    @Override
    public PageData<DictVO> page(DictQuery query, Class<? extends BaseQueryHandler<Dict, DictVO>> queryHandlerClass) {
        return super.page(query, queryHandlerClass);
    }

    @Override
    public List<DictVO> list(DictQuery query) {
        return super.list(query);
    }

    @Override
    public List<DictVO> list(DictQuery query, Class<? extends BaseQueryHandler<Dict, DictVO>> queryHandlerClass) {
        return super.list(query, queryHandlerClass);
    }

    @Override
    public Dict getById(Serializable id) {
        return super.getById(id);
    }

    @Override
    public DictVO getById(Serializable id, Class<? extends BaseQueryHandler<Dict, DictVO>> queryHandlerClass) {
        return super.getById(id, queryHandlerClass);
    }

    @Override
    public DictVO add(DictDTO dto) {
        return super.add(dto);
    }

    @Override
    public DictVO updateById(DictDTO dto) {
        return super.updateById(dto);
    }

    @Override
    public boolean removeById(Serializable id) {
        return super.removeById(id);
    }

    @Override
    public boolean removeById(Dict entity) {
        return super.removeById(entity);
    }
}
