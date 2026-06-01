package com.ash.system.controller;

import com.ash.common.mybatis.controller.BaseController;
import com.ash.system.entity.FileBusinessRelation;
import com.ash.system.pojo.dto.FileBusinessRelationDTO;
import com.ash.system.pojo.query.FileBusinessRelationQuery;
import com.ash.system.pojo.vo.FileBusinessRelationVO;
import com.ash.system.service.FileBusinessRelationService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文件业务关联 控制器
 */
@Api(tags = "文件业务关联")
@RestController
@RequestMapping("/fileBusinessRelation")
public class FileBusinessRelationController extends BaseController<FileBusinessRelation, FileBusinessRelationService, FileBusinessRelationDTO, FileBusinessRelationVO, FileBusinessRelationQuery> {

}
