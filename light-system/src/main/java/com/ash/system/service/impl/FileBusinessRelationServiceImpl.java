package com.ash.system.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.ash.system.entity.FileBusinessRelation;
import com.ash.system.mapper.FileBusinessRelationMapper;
import com.ash.system.pojo.dto.FileBusinessRelationDTO;
import com.ash.system.pojo.query.FileBusinessRelationQuery;
import com.ash.system.pojo.vo.FileBusinessRelationVO;
import com.ash.system.pojo.vo.FileInfoVO;
import com.ash.system.service.FileBusinessRelationService;
import com.ash.system.service.FileInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 文件业务关联 服务实现类
 */
@Service
public class FileBusinessRelationServiceImpl extends BaseServiceImpl<FileBusinessRelationMapper, FileBusinessRelation, FileBusinessRelationDTO, FileBusinessRelationVO, FileBusinessRelationQuery> implements FileBusinessRelationService {

    @Autowired
    private FileInfoService fileInfoService;

    @Override
    public FileBusinessRelationDTO beforeAddHandler(FileBusinessRelationDTO dto) {
        dto.setAttachGuid(UUID.randomUUID().toString());
        return dto;
    }

    @Override
    public void saveFileBusinessRelation(Long businessId, String businessTag, List<Long> fileIds) {
        if (CollectionUtil.isEmpty(fileIds)) return;
        for (Long fileId : fileIds
        ) {
            FileBusinessRelationDTO dto = new FileBusinessRelationDTO();
            dto.setBusinessId(businessId);
            dto.setBusinessTag(businessTag);
            dto.setFileId(fileId);
            add(dto);
        }
    }

    @Override
    public void updateFileBusinessRelation(Long businessId, String businessTag, List<Long> newFileIds) {
        List<Long> addIds = new ArrayList<>();
        List<Long> delIds = new ArrayList<>();
        // 获取当前业务相关的文件关系
        List<FileBusinessRelation> fileBusinessRelations = findFileBusinessRelations(businessId, businessTag);
        if (CollectionUtil.isNotEmpty(fileBusinessRelations)) {
            if (CollectionUtil.isEmpty(newFileIds)) {
                // 如果新文件ID列表为空，则所有旧文件都需要删除
                delIds = fileBusinessRelations.stream().map(FileBusinessRelation::getId).collect(Collectors.toList());
            } else {
                Map<Long, Long> oldFileIds = fileBusinessRelations.stream().collect(Collectors.toMap(t -> t.getFileId(), t -> t.getId()));
                // 找出需要删除的文件ID（存在于旧列表但不在新列表中的）
                delIds = oldFileIds.keySet().stream().filter(key -> !newFileIds.contains(key)).map(oldFileIds::get).collect(Collectors.toList());
                // 找出需要新增的文件ID（存在于新列表但不在旧列表中的）
                addIds = newFileIds.stream().filter(id -> !oldFileIds.containsKey(id)).collect(Collectors.toList());
            }
        } else if (CollectionUtil.isNotEmpty(newFileIds)) {
            // 如果没有现有关系且有新文件，则全部添加
            addIds = newFileIds;
        }
        // 删除已经没有的ids
        if (CollectionUtil.isNotEmpty(delIds)) {
            removeBatchByIds(delIds);
        }
        //保存新的ids
        if (CollectionUtil.isNotEmpty(addIds)) {
            saveFileBusinessRelation(businessId, businessTag, addIds);
        }
    }

    @Override
    public List<FileBusinessRelation> findFileBusinessRelations(Long businessId, String businessTag) {
        if (businessId == null || StrUtil.isBlank(businessTag)) return Arrays.asList();
        LambdaQueryWrapper<FileBusinessRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FileBusinessRelation::getBusinessId, businessId);
        queryWrapper.eq(FileBusinessRelation::getBusinessTag, businessTag);
        List<FileBusinessRelation> list = list(queryWrapper);
        return list;
    }

    @Override
    public List<FileBusinessRelation> findFileBusinessRelations(List<Long> businessIds, String businessTag) {
        if (CollectionUtil.isEmpty(businessIds) || StrUtil.isBlank(businessTag)) return Arrays.asList();
        LambdaQueryWrapper<FileBusinessRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(FileBusinessRelation::getBusinessId, businessIds);
        queryWrapper.eq(FileBusinessRelation::getBusinessTag, businessTag);
        List<FileBusinessRelation> list = list(queryWrapper);
        return list;
    }

    @Override
    public FileInfoVO findOneFileByBusinessIdAndTag(Long businessId, String businessTag) {
        List<FileInfoVO> fileInfoVOS = findFileByBusinessIdAndTag(businessId, businessTag);
        if (CollectionUtil.isNotEmpty(fileInfoVOS)) {
            return fileInfoVOS.get(0);
        }
        return null;
    }

    @Override
    public List<FileInfoVO> findFileByBusinessIdAndTag(Long businessId, String businessTag) {
        List<FileBusinessRelation> list = findFileBusinessRelations(businessId, businessTag);
        if (CollectionUtil.isEmpty(list)) return Arrays.asList();
        List<Long> fileIds = list.stream().map(FileBusinessRelation::getFileId).collect(Collectors.toList());
        return fileInfoService.getFileInfoByIds(fileIds);
    }

    @Override
    public Map<Long, List<FileInfoVO>> findFilesByBusinessIdsAndTag(List<Long> businessIds, String businessTag) {
        if (CollectionUtil.isEmpty(businessIds)) {
            return Collections.emptyMap();
        }

        // Step 1: 查询所有符合条件的 FileBusinessRelation
        List<FileBusinessRelation> relations = findFileBusinessRelationsBatch(businessIds, businessTag);
        if (CollectionUtil.isEmpty(relations)) {
            return businessIds.stream().collect(Collectors.toMap(Function.identity(), k -> Collections.emptyList()));
        }

        // Step 2: 按 businessId 分组
        Map<Long, List<FileBusinessRelation>> relationMap = relations.stream()
                .collect(Collectors.groupingBy(FileBusinessRelation::getBusinessId));

        // Step 3: 提取所有 fileId
        List<Long> allFileIds = relations.stream()
                .map(FileBusinessRelation::getFileId)
                .distinct()
                .collect(Collectors.toList());

        // Step 4: 批量查询文件信息
        List<FileInfoVO> fileInfoVOs = fileInfoService.getFileInfoByIds(allFileIds);
        if (CollectionUtil.isEmpty(fileInfoVOs)) {
            return relationMap.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            e -> Collections.emptyList()
                    ));
        }

        // Step 5: 构建 fileId -> FileInfoVO 的映射，便于后续查找
        Map<Long, FileInfoVO> fileInfoVOMap = fileInfoVOs.stream()
                .collect(Collectors.toMap(FileInfoVO::getId, Function.identity()));

        // Step 6: 构建最终结果：businessId -> List<FileInfoVO>
        return relationMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().stream()
                                .map(r -> fileInfoVOMap.get(r.getFileId()))
                                .filter(Objects::nonNull)
                                .collect(Collectors.toList())
                ));
    }

    /**
     * 批量查询多个 businessId 和 tag 对应的文件关系
     */
    private List<FileBusinessRelation> findFileBusinessRelationsBatch(List<Long> businessIds, String businessTag) {
        return baseMapper.selectList(new LambdaQueryWrapper<FileBusinessRelation>()
                .in(FileBusinessRelation::getBusinessId, businessIds)
                .eq(FileBusinessRelation::getBusinessTag, businessTag));
    }

    @Override
    public Map<Long, FileInfoVO> findFileByBusinessIdAndTag(List<Long> businessIds, String businessTag) {
        List<FileBusinessRelation> list = findFileBusinessRelations(businessIds, businessTag);
        if (CollectionUtil.isEmpty(list)) return new HashMap<>();
        List<Long> fileIds = list.stream().map(FileBusinessRelation::getFileId).collect(Collectors.toList());
        List<FileInfoVO> fileInfos = fileInfoService.getFileInfoByIds(fileIds);
        Map<Long, FileInfoVO> fileInfoMap = fileInfos.stream().collect(Collectors.toMap(FileInfoVO::getId, Function.identity()));

        Map<Long, FileInfoVO> resultMap = new HashMap<>();
        for (FileBusinessRelation relation : list) {
            FileInfoVO fileInfoVO = fileInfoMap.get(relation.getFileId());
            if (fileInfoVO != null) {
                resultMap.put(relation.getBusinessId(), fileInfoVO);
            }
        }
        return resultMap;
    }

    @Override
    public void removeFileBusinessRelation(Long businessId, String businessTag) {
        LambdaQueryWrapper<FileBusinessRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FileBusinessRelation::getBusinessId, businessId)
                .eq(FileBusinessRelation::getBusinessTag, businessTag);
        remove(queryWrapper);
    }

    @Override
    public Map<Long, Map<String, List<FileInfoVO>>> findFilesByBusinessIdsAndTags(List<Long> businessIds, List<String> businessTags) {
        if (CollectionUtil.isEmpty(businessIds) || CollectionUtil.isEmpty(businessTags)) return new HashMap<>();
        LambdaQueryWrapper<FileBusinessRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(FileBusinessRelation::getBusinessId, businessIds);
        queryWrapper.in(FileBusinessRelation::getBusinessTag, businessTags);
        List<FileBusinessRelation> list = list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) return new HashMap<>();
        // 先根据 businessTag 分组
        Map<String, List<FileBusinessRelation>> tagGroupMap = list.stream()
                .collect(Collectors.groupingBy(FileBusinessRelation::getBusinessTag));
        List<Long> fileIds = list.stream().map(FileBusinessRelation::getFileId).collect(Collectors.toList());
        List<FileInfoVO> fileInfoByIds = fileInfoService.getFileInfoByIds(fileIds);
        // 构建 fileId -> FileInfoVO 的映射，便于后续快速查找
        Map<Long, FileInfoVO> fileInfoMap = fileInfoByIds.stream()
                .collect(Collectors.toMap(FileInfoVO::getId, vo -> vo));
        // 最终结果结构
        Map<Long, Map<String, List<FileInfoVO>>> resultMap = new HashMap<>();
        // 遍历每个 businessId
        for (Long businessId : businessIds) {
            Map<String, List<FileInfoVO>> tagToFileMap = new HashMap<>();
            // 遍历每个 tag
            for (String tag : businessTags) {
                // 获取该 tag 下的所有 FileBusinessRelation
                List<FileBusinessRelation> relationsWithTag = tagGroupMap.getOrDefault(tag, Collections.emptyList());
                // 过滤出属于当前 businessId 的记录，并转换为 FileInfoVO
                List<FileInfoVO> files = relationsWithTag.stream()
                        .filter(r -> r.getBusinessId().equals(businessId))
                        .map(r -> fileInfoMap.get(r.getFileId()))
                        .filter(Objects::nonNull) // 排除找不到的文件
                        .collect(Collectors.toList());
                if (!files.isEmpty()) {
                    tagToFileMap.put(tag, files);
                }
            }
            if (!tagToFileMap.isEmpty()) {
                resultMap.put(businessId, tagToFileMap);
            }
        }
        return resultMap;
    }

}
