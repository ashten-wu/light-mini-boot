package com.ash.system.controller;

import com.ash.common.core.domain.R;
import com.ash.common.mybatis.controller.BaseController;
import com.ash.system.entity.Role;
import com.ash.system.pojo.dto.RoleDTO;
import com.ash.system.pojo.query.RoleQuery;
import com.ash.system.pojo.vo.RoleVO;
import com.ash.system.service.RoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

/**
 * 角色表 请求类
 */
@Api(tags = "角色表")
@RestController
@RequestMapping("/role")
public class RoleController extends BaseController<Role, RoleService, RoleDTO, RoleVO, RoleQuery> {

    @ApiOperation("切换启用状态")
    @PutMapping("/switchEnable/{id}")
    public R<Void> switchEnable(@ApiParam("角色ID") @PathVariable Long id) {
        getService().switchEnable(id);
        return R.ok("操作成功");
    }
}
