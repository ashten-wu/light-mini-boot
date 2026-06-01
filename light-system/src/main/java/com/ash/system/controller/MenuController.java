package com.ash.system.controller;

import com.ash.common.core.domain.R;
import com.ash.common.mybatis.controller.BaseController;
import com.ash.system.entity.Menu;
import com.ash.system.pojo.dto.MenuDTO;
import com.ash.system.pojo.query.MenuQuery;
import com.ash.system.pojo.vo.MenuTreeVO;
import com.ash.system.pojo.vo.MenuVO;
import com.ash.system.service.MenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
* 菜单表 请求类
*/
@Api(tags = "菜单表")
@RestController
@RequestMapping("/menu")
public class MenuController extends BaseController<Menu, MenuService, MenuDTO, MenuVO, MenuQuery> {

    @ApiOperation("查询菜单树")
    @GetMapping("/tree")
    public R<List<MenuTreeVO>> tree(MenuQuery query) {
        return R.ok("查询成功", getService().getMenuTree(query));
    }
}
