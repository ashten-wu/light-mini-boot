package com.ash.system.mapper;

import com.ash.system.entity.Role;
import com.ash.system.pojo.vo.RoleSimpleVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* 角色表 Mapper接口
* @author Create by generator at 2025/4/17
*/
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
    
    /**
     * 查询角色列表的简单信息
     * @param roleIds
     * @return
     */
    List<RoleSimpleVO> selectRoleSimpleByIds(@Param("roleIds") List<Long> roleIds);
    
    /**
     * 查询单个角色的简单信息
     * @param roleId 角色ID
     * @return
     */
    RoleSimpleVO selectRoleSimpleById(@Param("roleId") Long roleId);
}
