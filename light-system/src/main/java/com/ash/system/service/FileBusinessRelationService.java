package com.ash.system.service;

import com.ash.common.mybatis.service.BaseService;
import com.ash.system.entity.FileBusinessRelation;
import com.ash.system.pojo.dto.FileBusinessRelationDTO;
import com.ash.system.pojo.query.FileBusinessRelationQuery;
import com.ash.system.pojo.vo.FileBusinessRelationVO;
import com.ash.system.pojo.vo.FileInfoVO;

import java.util.List;
import java.util.Map;

/**
 * 文件业务关联 服务类
 */
public interface FileBusinessRelationService extends BaseService<FileBusinessRelation, FileBusinessRelationDTO, FileBusinessRelationVO, FileBusinessRelationQuery> {

    void saveFileBusinessRelation(Long businessId, String businessTag, List<Long> fileIds);

    void updateFileBusinessRelation(Long businessId, String businessTag, List<Long> fileIds);

    List<FileBusinessRelation> findFileBusinessRelations(Long businessId, String businessTag);

    List<FileBusinessRelation> findFileBusinessRelations(List<Long> businessIds, String businessTag);

    FileInfoVO findOneFileByBusinessIdAndTag(Long businessId, String businessTag);

    List<FileInfoVO> findFileByBusinessIdAndTag(Long businessId, String businessTag);

    Map<Long, List<FileInfoVO>> findFilesByBusinessIdsAndTag(List<Long> businessId, String businessTag);

    Map<Long, FileInfoVO> findFileByBusinessIdAndTag(List<Long> businessIds, String businessTag);

    /**
     * 移除文件关联关系
     * @param businessId  业务ID
     * @param businessTag 标签
     */
    void removeFileBusinessRelation(Long businessId, String businessTag);

    Map<Long, Map<String, List<FileInfoVO>>> findFilesByBusinessIdsAndTags(List<Long> businessIds, List<String> businessTags);
}
