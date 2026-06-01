package com.ash.system.controller;

import com.ash.common.core.domain.R;
import com.ash.common.mybatis.controller.BaseController;
import com.ash.system.entity.Dict;
import com.ash.system.pojo.dto.DictDTO;
import com.ash.system.pojo.query.DictQuery;
import com.ash.system.pojo.vo.DictDataVO;
import com.ash.system.pojo.vo.DictVO;
import com.ash.system.service.DictDataService;
import com.ash.system.service.DictService;
import com.ash.system.util.DictUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * 系统字典 控制器
 */
@Api(tags = "系统字典管理")
@RestController
@RequestMapping("/dict")
public class DictController extends BaseController<Dict, DictService, DictDTO, DictVO, DictQuery> {

    @Autowired
    private DictDataService dictDataService;

    @ApiOperation("根据dictCode查询字典数据")
    @GetMapping("/code/{code}")
    public R<List<DictDataVO>> findByDictCode(@PathVariable @ApiParam("字典编码") String code) {
        return R.ok(dictDataService.findByDictCode(code));
    }

    @ApiOperation("校验字典值是否有效")
    @GetMapping("/valid")
    public R<Boolean> dictValid(@ApiParam("字典编码") String code, @ApiParam("字典值") String value) {
        return R.ok("", DictUtil.isValid(code, value));
    }
}
