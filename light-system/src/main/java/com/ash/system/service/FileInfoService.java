package com.ash.system.service;

import com.ash.system.entity.FileInfo;
import com.ash.common.mybatis.service.BaseService;
import com.ash.system.pojo.dto.FileInfoDTO;
import com.ash.system.pojo.query.FileInfoQuery;
import com.ash.system.pojo.vo.FileInfoVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

/**
* 文件信息表 服务类
* @author Create by generator at 2025/4/17
*/
public interface FileInfoService extends BaseService<FileInfo, FileInfoDTO, FileInfoVO, FileInfoQuery> {
    
    /**
     * 查询文件信息
     * @param id 文件ID
     * @return
     */
    public FileInfoVO getFileInfoById(Long id);
    
    /**
     * 根据多个文件ID查询文件信息
     * @param ids
     * @return
     */
    public List<FileInfoVO> getFileInfoByIds(List<Long> ids);
    
    /**
     * 单个文件上传
     * @param file
     * @return
     */
    public FileInfoVO upload(MultipartFile file) throws Exception;
    
    /**
     * 上传单个文件
     * @param file
     * @return
     * @throws Exception
     */
    public FileInfoVO upload(File file) throws Exception;
    
    /**
     * 多个文件上传
     * @param files
     * @return
     */
    public List<FileInfoVO> uploadBatch(MultipartFile[] files) throws Exception;
}
