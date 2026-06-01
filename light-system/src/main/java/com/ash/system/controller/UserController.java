package com.ash.system.controller;

import com.ash.common.core.domain.Progress;
import com.ash.common.core.domain.R;
import com.ash.common.mybatis.controller.BaseController;
import com.ash.system.entity.User;
import com.ash.system.export.async.UserExportExcel;
import com.ash.system.pojo.dto.UserDTO;
import com.ash.system.pojo.query.UserQuery;
import com.ash.system.pojo.vo.UserVO;
import com.ash.system.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
* 用户信息管理
*/
@Api(tags = "用户表")
@RestController
@RequestMapping("/user")
public class UserController extends BaseController<User, UserService, UserDTO, UserVO, UserQuery> {

    @Autowired
    private UserExportExcel userExportExcel;

    @ApiOperation("异步导出Excel")
    @GetMapping("/asyncExport")
    public R<String> asyncExport(UserQuery query) {
        return R.ok("执行导出成功", userExportExcel.asyncExport(query));
    }

    @ApiOperation("获取导出进度")
    @GetMapping("/getProgress/{taskId}")
    public R<Progress> getProgress(@ApiParam("任务ID") @PathVariable String taskId) {
        return R.ok("查询成功", userExportExcel.getProgress(taskId));
    }

    @ApiOperation("下载Excel")
    @PostMapping("/downLoadExcel")
    public void downLoadExcel(HttpServletResponse response, @ApiParam("任务ID") @RequestParam String taskId) throws Exception {
        userExportExcel.downLoadExcel(response, taskId);
    }
}
