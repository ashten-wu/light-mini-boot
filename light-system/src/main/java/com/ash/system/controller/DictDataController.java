package com.ash.system.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.ash.common.core.domain.R;
import com.ash.common.core.validation.AddGroup;
import com.ash.common.mybatis.controller.BaseController;
import com.ash.system.entity.DictData;
import com.ash.system.pojo.dto.DictDataDTO;
import com.ash.system.pojo.query.DictDataQuery;
import com.ash.system.pojo.vo.DictDataTreeVO;
import com.ash.system.pojo.vo.DictDataVO;
import com.ash.system.service.DictDataService;
import com.ash.system.util.ValidationUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统字典数据 控制器
 */
@Api(tags = "系统字典数据管理")
@RestController
@RequestMapping("/dictData")
public class DictDataController extends BaseController<DictData, DictDataService, DictDataDTO, DictDataVO, DictDataQuery> {

    @ApiOperation("批量添加")
    @PostMapping("addBatch")
    public R<List<DictDataVO>> addBatch(@RequestBody List<DictDataDTO> dtoList) {
        List<DictDataVO> dictDataList = new ArrayList<>();
        for (DictDataDTO dto : dtoList) {
            List<String> validated = ValidationUtil.validate(dto, AddGroup.class);
            if (CollectionUtil.isNotEmpty(validated)) {
                throw new RuntimeException(validated.toString());
            }
            dictDataList.add(super.add(dto).getData());
        }
        return R.ok("添加成功", dictDataList);
    }

    @ApiOperation("获取字典数据树")
    @GetMapping("/getTree")
    public R<List<DictDataTreeVO>> getTree(DictDataQuery query) {
        return R.ok("获取成功", getService().getTree(query));
    }
}
