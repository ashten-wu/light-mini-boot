package com.ash.system.mapper;

import com.ash.system.entity.UserOrg;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
* 用户-机构关联表 Mapper接口
*/
@Mapper
public interface UserOrgMapper extends BaseMapper<UserOrg> {

    /**
     * 统计某个组织及其所有子孙组织下的用户数（去重）
     * @param orgId 组织ID
     * @return 用户数
     */
    Long countUsersByOrgIdWithChildren(@Param("orgId") Long orgId);

    /**
     * 批量统计多个组织及其所有子孙组织下的用户数（去重）
     * @param orgIds 组织ID列表
     * @return 组织ID -> 用户数的映射
     */
    List<Map<String, Object>> countUsersByOrgIdsWithChildren(@Param("orgIds") List<Long> orgIds);
}
