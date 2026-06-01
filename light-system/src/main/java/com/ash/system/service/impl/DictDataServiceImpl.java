package com.ash.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ash.common.core.exception.TipException;
import com.ash.common.mybatis.handler.BaseQueryHandler;
import com.ash.common.mybatis.page.PageData;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.ash.system.entity.Dict;
import com.ash.system.entity.DictData;
import com.ash.system.enums.DictTypeEnum;
import com.ash.system.mapper.DictDataMapper;
import com.ash.system.pojo.dto.DictDataDTO;
import com.ash.system.pojo.query.DictDataQuery;
import com.ash.system.pojo.vo.DictDataTreeVO;
import com.ash.system.pojo.vo.DictDataVO;
import com.ash.system.service.DictDataService;
import com.ash.system.service.DictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统字典数据 服务实现类
 */
@Service
public class DictDataServiceImpl extends BaseServiceImpl<DictDataMapper, DictData, DictDataDTO, DictDataVO, DictDataQuery> implements DictDataService {

    @Lazy
    @Autowired
    private DictService dictService;

    private final Long ROOT_MENU_ID = 1911111111111111111L;

    @Override
    public DictDataDTO beforeAddOrUpdateHandler(DictDataDTO dto) {
        if (!dictService.isExist(dto.getDictId())) {
            throw new RuntimeException("不存在字典：" + dto.getDictId());
        }

        if (existDictValue(dto.getId(), dto.getDictId(), dto.getDictValue())) {
            throw new TipException("该字典中存在相同的值：" + dto.getDictValue());
        }

        return dto;
    }

    @Override
    public boolean existDictValue(Long id, Long dictId, String dictValue) {
        LambdaQueryWrapper<DictData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DictData::getDictValue, dictValue);
        queryWrapper.eq(DictData::getDictId, dictId);
        queryWrapper.ne(id != null, DictData::getId, id);
        return count(queryWrapper) > 0;
    }

    @Override
    public List<DictDataVO> findByDictCode(String dictCode) {
        Dict dict = dictService.findByDictCode(dictCode);
        if (dict == null) {
            return Collections.emptyList();
        }

        List<DictData> dictDataList = findByDictId(dict.getId());

        return BeanUtil.copyToList(dictDataList, DictDataVO.class);
    }

    public List<DictData> findByDictId(Long dictId) {
        LambdaQueryWrapper<DictData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DictData::getDictId, dictId)
                .orderByAsc(DictData::getCreateTime);
        return list(queryWrapper);
    }

    @Override
    public String findLabelByDictIdAndDictValue(Long dictId, String dictValue) {
        LambdaQueryWrapper<DictData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DictData::getDictId, dictId);
        queryWrapper.eq(DictData::getDictValue, dictValue);
        DictData dictData = getOne(queryWrapper);
        return Objects.isNull(dictData) ? null : dictData.getDictLabel();
    }

    @Override
    public PageData<DictDataVO> page(DictDataQuery query) {
        return super.page(query);
    }

    @Override
    public PageData<DictDataVO> page(DictDataQuery query, Class<? extends BaseQueryHandler<DictData, DictDataVO>> queryHandlerClass) {
        return super.page(query, queryHandlerClass);
    }

    @Override
    public DictDataVO updateById(DictDataDTO dto) {
        return super.updateById(dto);
    }

    @Override
    public DictDataVO add(DictDataDTO dto) {
        return super.add(dto);
    }

    @Override
    public boolean removeById(Serializable id) {
        return super.removeById(id);
    }

    /**
     * 删除字典数据且删除子孙字典数据
     * @param id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        this.removeById(id);

        List<DictData> children = getChildren(id);
        if (CollectionUtil.isNotEmpty(children)) {
            children.forEach(child -> {
                deleteById(child.getId());
            });
        }
    }

    /**
     * 获取子字典数据
     * @param id
     * @return
     */
    private List<DictData> getChildren(Long id) {
        LambdaQueryWrapper<DictData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DictData::getParentId, id);
        return list(queryWrapper);
    }

    /**
     * 根据字典ID删除字典数据
     * @param dictId
     */
    @Override
    public void deleteByDictId(Long dictId) {
        LambdaQueryWrapper<DictData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DictData::getDictId, dictId);
        remove(queryWrapper);
    }

    @Override
    public boolean removeById(DictData entity) {
        return super.removeById(entity);
    }

    @Override
    public DictData findOneByLabel(Long dictId, String label) {
        List<DictData> dataList = findByLabel(dictId, label);
        if (dataList.size() > 1) {
            throw new TipException(label + " 标签存在多个字典值");
        }
        if (dataList.size() == 1) {
            return dataList.get(0);
        }
        return null;
    }

    @Override
    public List<DictData> findByLabel(Long dictId, String label) {
        if (dictId == null || StrUtil.isBlank(label)) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<DictData> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(DictData::getDictId, dictId);
        queryWrapper.eq(DictData::getDictLabel, label);
        return list(queryWrapper);
    }

    @Override
    public DictData findOneByValue(Long dictId, String value) {
        LambdaQueryWrapper<DictData> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(DictData::getDictId, dictId);
        queryWrapper.eq(DictData::getDictValue, value);
        List<DictData> list = list(queryWrapper);
        if (list.size() > 1) {
            throw new TipException(value + " 值存在多个字典值");
        }
        return list.size() == 1 ? list.get(0) : null;
    }

    /**
     * 获取字典数据树
     * @param query
     * @return
     */
    @Override
    public List<DictDataTreeVO> getTree(DictDataQuery query) {
        Long dictId = query.getDictId();
        if (ObjectUtil.isNull(dictId)) {
            throw new TipException("字典ID不能为空");
        }

        List<DictDataTreeVO> rootTree = new ArrayList<>();

        Dict dict = dictService.getById(dictId);
        if (ObjectUtil.isNull(dict)) {
            throw new TipException("字典不存在");
        }

        Integer dictType = dict.getDictType();
        if (!DictTypeEnum.TREE.getValue().equals(dictType)) {
            // 不是树结构的字典
            return rootTree;
        }

        QueryWrapper<DictData> queryWrapper = this.handleQueryWrapper(query);
        List<DictData> allDictData = list(queryWrapper);
        if (CollectionUtil.isNotEmpty(allDictData)) {
            List<DictDataTreeVO> allTree = BeanUtil.copyToList(allDictData, DictDataTreeVO.class);

            rootTree = buildDictDataTree(allTree);
        }

        return rootTree;
    }

    /**
     * 构建树结构
     */
    private List<DictDataTreeVO> buildDictDataTree(List<DictDataTreeVO> allTree) {
        List<DictDataTreeVO> rootTree = new ArrayList<>(); // 根节点

        // 如果为空直接返回空集合
        if (CollectionUtil.isEmpty(allTree)) {
            return rootTree;
        }

        // key = 字典数据ID，value = 字典对象
        Map<Long, DictDataTreeVO> allTreeMap = allTree.stream().collect(Collectors.toMap(t -> t.getId(), t -> t));

        allTree.forEach(t -> {
            Long parentId = t.getParentId();
            if (ObjectUtil.isNull(parentId) || ROOT_MENU_ID.equals(parentId)) {
                rootTree.add(t); // 根菜单
            } else {
                DictDataTreeVO parentMenu = allTreeMap.get(parentId);
                if (parentMenu != null) {
                    List<DictDataTreeVO> children = parentMenu.getChildren();
                    if (children == null) {
                        children = new ArrayList<>();
                        parentMenu.setChildren(children);
                    }
                    children.add(t);
                } else {
                    rootTree.add(t);
                }
            }
        });

        return rootTree;
    }
}
