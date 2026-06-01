package com.ash.system.service;

import com.ash.common.mybatis.service.BaseService;
import com.ash.system.entity.UserSystemScope;
import com.ash.system.pojo.dto.UserSystemScopeBatchDTO;
import com.ash.system.pojo.dto.UserSystemScopeDTO;
import com.ash.system.pojo.query.UserSystemScopeQuery;
import com.ash.system.pojo.vo.UserSystemScopeSelectedVO;
import com.ash.system.pojo.vo.UserSystemScopeVO;

import java.util.List;

/**
 * 用户系统资源权限表服务类
 */
public interface UserSystemScopeService extends BaseService<UserSystemScope, UserSystemScopeDTO, UserSystemScopeVO, UserSystemScopeQuery> {

    void batchSave(UserSystemScopeBatchDTO dto);

    List<UserSystemScopeSelectedVO> listSelected(UserSystemScopeQuery query);
}
