package com.ash.system.controller;

import com.ash.common.core.domain.R;
import com.ash.common.mybatis.controller.BaseController;
import com.ash.system.entity.FileInfo;
import com.ash.system.pojo.dto.FileInfoDTO;
import com.ash.system.pojo.query.FileInfoQuery;
import com.ash.system.pojo.vo.FileInfoVO;
import com.ash.system.service.FileInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件信息表 请求类
 */
@Api(tags = "文件信息表")
@RestController
@RequestMapping("/fileInfo")
public class FileInfoController extends BaseController<FileInfo, FileInfoService, FileInfoDTO, FileInfoVO, FileInfoQuery> {

    @ApiOperation("单文件上传")
    @PostMapping("/upload")
    public R<FileInfoVO> upload(@ApiParam("文件") @RequestParam("file") MultipartFile file) throws Exception {
        return R.ok("上传成功", getService().upload(file));
    }

    @ApiOperation("多文件上传")
    @PostMapping("/uploadBatch")
    public R<List<FileInfoVO>> uploadBatch(@ApiParam("文件列表") @RequestParam("files") MultipartFile[] files) throws Exception {
        return R.ok("上传成功", getService().uploadBatch(files));
    }
}
