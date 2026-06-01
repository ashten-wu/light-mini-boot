package com.ash.system.controller;

import com.ash.common.mybatis.controller.BaseController;
import com.ash.system.entity.System;
import com.ash.system.pojo.dto.SystemDTO;
import com.ash.system.pojo.query.SystemQuery;
import com.ash.system.pojo.vo.SystemVO;
import com.ash.system.service.SystemService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
* 系统信息表 请求类
*/
@Api(tags = "系统信息表")
@RestController
@RequestMapping("/system")
public class SystemController extends BaseController<System, SystemService, SystemDTO, SystemVO, SystemQuery> {

}
