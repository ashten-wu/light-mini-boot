package com.ash.system.service;

import com.ash.common.mybatis.service.BaseService;
import com.ash.system.entity.Dict;
import com.ash.system.pojo.dto.DictDTO;
import com.ash.system.pojo.query.DictQuery;
import com.ash.system.pojo.vo.DictVO;

import java.util.List;

/**
 * 系统字典 服务类
 */
public interface DictService extends BaseService<Dict, DictDTO, DictVO, DictQuery> {

    /**
     * 是否存在字典编码
     * @param id
     * @param dictCode
     * @return
     */
    boolean existDictCode(Long id, String dictCode);

    /**
     * 根据字典编码查询字典
     * @param dictCode
     * @return
     */
    Dict findByDictCode(String dictCode);

    /**
     * 根据字典编码查询字典值
     * @param dictCode
     * @return
     */
    List<String> findValuesByDictCode(String dictCode);

    /**
     * 根据字典常量查询字典标签
     * @param dictConstant
     * @param dictValue
     * @return
     */
    String findDictLabel(String dictConstant, String dictValue);
}
