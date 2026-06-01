package com.ash.system.controller;

import com.ash.common.core.domain.R;
import com.ash.common.mybatis.controller.BaseController;
import com.ash.system.entity.Org;
import com.ash.system.pojo.dto.OrgDTO;
import com.ash.system.pojo.query.OrgQuery;
import com.ash.system.pojo.vo.OrgVO;
import com.ash.system.service.OrgService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
* 组织表 请求类
*/
@Api(tags = "组织表")
@RestController
@RequestMapping("/org")
public class OrgController extends BaseController<Org, OrgService, OrgDTO, OrgVO, OrgQuery> {

    @ApiOperation("查询组织树")
    @GetMapping("/tree")
    public R<List<OrgVO>> tree(OrgQuery query) {
        return R.ok("查询成功", getService().treeList(query));
    }
}
