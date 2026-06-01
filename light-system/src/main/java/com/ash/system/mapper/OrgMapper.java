package com.ash.system.mapper;

import com.ash.system.entity.Org;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* 组织表 Mapper接口
*/
@Mapper
public interface OrgMapper extends BaseMapper<Org> {

    /**
     * 根据父ID查询子孙机构（不含自身）
     * @param parentId 父ID
     * @return
     */
    List<Org> selectDescendantsByParentId(@Param("parentId") Long parentId);
}
