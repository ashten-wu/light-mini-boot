package com.ash.system.service;

import com.ash.common.core.domain.login.LoginRole;
import com.ash.system.entity.Role;
import com.ash.common.mybatis.service.BaseService;
import com.ash.system.pojo.dto.RoleDTO;
import com.ash.system.pojo.query.RoleQuery;
import com.ash.system.pojo.vo.RoleSimpleVO;
import com.ash.system.pojo.vo.RoleVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
* 角色表 服务类
* @author Create by generator at 2025/4/17
*/
public interface RoleService extends BaseService<Role, RoleDTO, RoleVO, RoleQuery> {
    
    /**
     * 根据角色编码获取角色
     * @param code 角色编码
     * @return
     */
    public Role getRoleByCode(String code);
    
    /**
     * 根据角色编码集合获取角色
     * @param codes
     * @return
     */
    public List<RoleVO> listRoleByCodes(List<String> codes);
    
    /**
     * 获取多个角色的简单信息
     * @param roleIds 角色ID集合
     * @return
     */
    public List<RoleSimpleVO> listRoleSimpleByIds(List<Long> roleIds);
    
    /**
     * 获取角色的简单信息
     * @param id 角色ID
     * @return
     */
    public RoleSimpleVO getRoleSimpleById(Long id);
    
    /**
     * 获取登录角色
     * @param id 当前登录角色ID
     * @return
     */
    public LoginRole getLoginRole(Long id);
    
    /**
     * 切换启用状态
     * @param id 角色ID
     */
    public void switchEnable(Long id);
    
    /**
     * 初始化默认角色
     */
    public void initDefaultRole();
}
