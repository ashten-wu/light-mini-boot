package com.ash.system.service;

import com.ash.system.entity.Menu;
import com.ash.common.mybatis.service.BaseService;
import com.ash.system.pojo.dto.MenuDTO;
import com.ash.system.pojo.query.MenuQuery;
import com.ash.system.pojo.vo.MenuTreeVO;
import com.ash.system.pojo.vo.MenuVO;

import java.util.List;

/**
* 菜单表 服务类
* @author Create by generator at 2025/4/17
*/
public interface MenuService extends BaseService<Menu, MenuDTO, MenuVO, MenuQuery> {
    
    /**
     * 获取菜单树
     * @param query
     * @return
     */
    public List<MenuTreeVO> getMenuTree(MenuQuery query);
    
    /**
     * 获取菜单对象的树结构
     * @param menus
     * @return
     */
    public List<MenuTreeVO> getMenuTreeByMenu(List<Menu> menus);
    
    /**
     * 根据id集合获取菜单对象（是否启用）
     * @param ids 菜单ID
     * @param isEnable 是否启用
     * @return
     */
    public List<Menu> listMenuByIds(List<Long> ids, Boolean isEnable);
    
    /**
     * 是否存在该权限字符的菜单
     * @param permission 权限字符
     * @return
     */
    public boolean isExistByPermission(String permission);
    
    /**
     * 切换启用状态
     * @param id 菜单ID
     */
    public void switchEnable(Long id);
    
    /**
     * 删除菜单
     * @param id
     */
    public void deleteById(Long id);
}
