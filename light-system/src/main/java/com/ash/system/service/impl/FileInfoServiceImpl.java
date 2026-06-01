package com.ash.system.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import com.ash.common.core.upload.UploadFile;
import com.ash.system.entity.FileInfo;
import com.ash.system.pojo.dto.FileInfoDTO;
import com.ash.system.pojo.query.FileInfoQuery;
import com.ash.system.pojo.vo.FileInfoVO;
import com.ash.system.mapper.FileInfoMapper;
import com.ash.system.service.FileInfoService;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
* 文件信息表 服务实现类
* @author Create by generator at 2025/4/17
*/
@Service
public class FileInfoServiceImpl extends BaseServiceImpl<FileInfoMapper, FileInfo, FileInfoDTO, FileInfoVO, FileInfoQuery> implements FileInfoService {
    
    @Autowired
    private UploadFile uploadFile;
    
    @Override
    public FileInfoVO afterQueryHandler(FileInfo entity) {
        return new FileInfoVO(entity); // 初始化url
    }
    
    @Override
    public List<FileInfoVO> afterQueryHandler(List<FileInfo> list) {
        List<FileInfoVO> vos = list.stream().map(f -> {
            return new FileInfoVO(f);
        }).collect(Collectors.toList());
        
        return vos;
    }
    
    /**
     * 获取文件信息
     * @param id 文件ID
     * @return
     */
    @Override
    public FileInfoVO getFileInfoById(Long id) {
        FileInfo fileInfo = getById(id);
        return afterQueryHandler(fileInfo);
    }
    
    @Override
    public List<FileInfoVO> getFileInfoByIds(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids))return Collections.emptyList();
        LambdaQueryWrapper<FileInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(FileInfo::getId,ids);
        List<FileInfo> list = list(queryWrapper);
        if (CollectionUtil.isEmpty(list))return Collections.emptyList();
        return afterQueryHandler(list);
    }
    
    /**
     * 上传文件
     * @param file
     * @return 返回文件信息
     * @throws Exception
     */
    @Override
    public FileInfoVO upload(MultipartFile file) throws Exception {
        String filename = file.getOriginalFilename();
        byte[] bytes = file.getBytes();
        
        FileInfo fileInfo = new FileInfo();
        fileInfo.setName(filename);
        String md5 = DigestUtils.md5DigestAsHex(bytes);
        fileInfo.setMd5(md5);
        fileInfo.setSize(file.getSize());
        fileInfo.setType(FileUtil.getSuffix(filename));
        fileInfo.setMimeType(file.getContentType());
        
        String url = uploadFile.upload(file);
        fileInfo.setUrl(url);
        
        save(fileInfo); // 保存到文件表
        
        FileInfoVO fileInfoVO = new FileInfoVO(fileInfo);
        
        return fileInfoVO;
    }
    
    /**
     * 上传单个文件
     * @param file
     * @return
     * @throws Exception
     */
    @Override
    public FileInfoVO upload(File file) throws Exception {
        String filename = FileUtil.getName(file);
        
        byte[] bytes = FileUtil.readBytes(file);
        
        FileInfo fileInfo = new FileInfo();
        fileInfo.setName(filename);
        String md5 = DigestUtils.md5DigestAsHex(bytes);
        fileInfo.setMd5(md5);
        fileInfo.setSize(Long.valueOf(bytes.length));
        fileInfo.setType(FileUtil.getSuffix(filename));
        fileInfo.setMimeType(FileUtil.getMimeType(filename));
        
        String url = uploadFile.upload(file);
        fileInfo.setUrl(url);
        
        save(fileInfo); // 保存到文件表
        
        FileInfoVO fileInfoVO = new FileInfoVO(fileInfo);
        
        return fileInfoVO;
    }
    
    /**
     * 上传多个文件
     * @param files
     * @return
     * @throws Exception
     */
    @Override
    public List<FileInfoVO> uploadBatch(MultipartFile[] files) throws Exception {
        List<FileInfo> fileInfos = new ArrayList<>();
        for (MultipartFile file : files) {
            String filename = file.getOriginalFilename();
            
            FileInfo fileInfo = new FileInfo();
            fileInfo.setName(filename);
            String md5 = DigestUtils.md5DigestAsHex(file.getBytes());
            fileInfo.setMd5(md5);
            fileInfo.setSize(file.getSize());
            fileInfo.setType(FileUtil.getSuffix(filename));
            fileInfo.setMimeType(file.getContentType());
            
            String url = uploadFile.upload(file);
            fileInfo.setUrl(url);
            
            fileInfos.add(fileInfo);
        }
        
        List<FileInfoVO> vos = new ArrayList<>();
        if(CollectionUtil.isNotEmpty(fileInfos)) {
            this.saveBatch(fileInfos); // 保存到文件表
            
            vos = fileInfos.stream().map(f -> {
                return new FileInfoVO(f);
            }).collect(Collectors.toList());
        }
        
        return vos;
    }
}
