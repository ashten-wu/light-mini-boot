package com.ash.system.service;

import com.ash.system.entity.System;
import com.ash.common.mybatis.service.BaseService;
import com.ash.system.pojo.dto.SystemDTO;
import com.ash.system.pojo.query.SystemQuery;
import com.ash.system.pojo.vo.SystemVO;

/**
* 系统信息表 服务类
*/
public interface SystemService extends BaseService<System, SystemDTO, SystemVO, SystemQuery> {

    /**
     * 根据系统编码获取系统
     * @param code 系统编码
     * @return
     */
    public System getByCode(String code);
}
