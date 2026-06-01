package com.ash.system.service;

import com.ash.common.mybatis.service.BaseService;
import com.ash.system.entity.DictData;
import com.ash.system.pojo.dto.DictDataDTO;
import com.ash.system.pojo.query.DictDataQuery;
import com.ash.system.pojo.vo.DictDataTreeVO;
import com.ash.system.pojo.vo.DictDataVO;

import java.util.List;

/**
 * 系统字典数据 服务类
 */
public interface DictDataService extends BaseService<DictData, DictDataDTO, DictDataVO, DictDataQuery> {

    /**
     * 判断字典数据是否存在
     * @param id
     * @param dictId
     * @param dictValue
     * @return
     */
    boolean existDictValue(Long id, Long dictId, String dictValue);

    /**
     * 根据字典编码查询字典数据
     * @param dictCode
     * @return
     */
    List<DictDataVO> findByDictCode(String dictCode);

    /**
     * 根据字典ID和字典值查询字典标签
     * @param dictId
     * @param dictValue
     * @return
     */
    String findLabelByDictIdAndDictValue(Long dictId, String dictValue);

    /**
     * 根据字典ID和字典标签查询字典数据
     * @param dictId
     * @param label
     * @return
     */
    DictData findOneByLabel(Long dictId, String label);

    /**
     * 根据字典ID和字典值查询字典数据
     * @param dictId
     * @param value
     * @return
     */
    DictData findOneByValue(Long dictId, String value);

    /**
     * 根据字典ID和字典标签查询字典数据
     * @param dictId
     * @param label
     * @return
     */
    List<DictData> findByLabel(Long dictId, String label);

    /**
     * 获取字典树
     * @param query
     * @return
     */
    List<DictDataTreeVO> getTree(DictDataQuery query);

    /**
     * 删除字典数据
     * @param id
     */
    void deleteById(Long id);

    /**
     * 根据字典ID删除字典数据
     * @param dictId
     */
    void deleteByDictId(Long dictId);
}
