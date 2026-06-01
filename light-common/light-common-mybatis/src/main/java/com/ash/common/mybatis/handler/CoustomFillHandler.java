package com.ash.common.mybatis.handler;

import cn.hutool.core.util.ObjectUtil;
import com.ash.common.core.constants.UserConstant;
import com.ash.common.core.domain.login.LoginUser;
import com.ash.common.mybatis.entity.BaseEntity;
import com.ash.common.satoken.domain.LoginHelper;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 自定义填充器
 * @author wuzw
 * @since 2025/2/7
 */
@Component
@Slf4j
public class CoustomFillHandler implements MetaObjectHandler {
    
    @Override
    public void insertFill(MetaObject metaObject) {
        try {
            Object object = metaObject.getOriginalObject();
            if (ObjectUtil.isNotNull(object) && object instanceof BaseEntity) {
                BaseEntity baseEntity = (BaseEntity) object;
                
                // 获取当前时间作为创建时间和更新时间，如果创建时间不为空，则使用创建时间，否则使用当前时间
                Date current = ObjectUtil.isNotNull(baseEntity.getCreateTime())
                        ? baseEntity.getCreateTime() : new Date();
                
                baseEntity.setCreateTime(current);
                baseEntity.setUpdateTime(current);
                
                // 如果创建人为空，则填充当前登录用户的信息
                if (ObjectUtil.isNull(baseEntity.getCreateBy())) {
                    LoginUser loginUser = getLoginUser();
                    Long userId = UserConstant.USER_AMIND_ID; // 默认管理员
                    if (ObjectUtil.isNotNull(loginUser)) {
                        userId = loginUser.getUserId();
                    }
                    
                    // 填充创建人、更新人
                    baseEntity.setCreateBy(userId);
                    baseEntity.setUpdateBy(userId);
                }
                baseEntity.setDeleted(0);
            } else {
                Date date = new Date();
                LoginUser loginUser = getLoginUser();
                Long userId = UserConstant.USER_AMIND_ID; // 默认管理员
                if (ObjectUtil.isNotNull(loginUser)) {
                    userId = loginUser.getUserId();
                }
                
                this.strictInsertFill(metaObject, "createBy", Long.class, userId);
                this.strictInsertFill(metaObject, "createTime", Date.class, date);
                this.strictInsertFill(metaObject, "updateBy", Long.class, userId);
                this.strictInsertFill(metaObject, "updateTime", Date.class, date);
                this.strictInsertFill(metaObject, "deleted", Integer.class, 0);
            }
        } catch (Exception e) {
            log.error("自动填充异常：", e);
        }
    }
    
    /**
     * 更新时自动填充
     * @param metaObject
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        try {
            Object object = metaObject.getOriginalObject();
            if(ObjectUtil.isNotNull(object) && object instanceof BaseEntity) {
                BaseEntity baseEntity = (BaseEntity) object;
                
                // 如果修改人为空
                if (ObjectUtil.isNull(baseEntity.getUpdateBy())) {
                    LoginUser loginUser = getLoginUser();
                    Long userId = UserConstant.USER_AMIND_ID;
                    if(ObjectUtil.isNotNull(loginUser)) {
                        userId = loginUser.getUserId();
                    }
                    
                    // 更新修改人信息
                    baseEntity.setUpdateBy(userId);
                    baseEntity.setUpdateTime(new Date());
                }
            } else {
                LoginUser loginUser = getLoginUser();
                Long userId = UserConstant.USER_AMIND_ID;
                if(ObjectUtil.isNotNull(loginUser)) {
                    userId = loginUser.getUserId();
                }
                this.strictUpdateFill(metaObject, "updateTime", Date.class, new Date());
                this.strictInsertFill(metaObject, "updateBy", Long.class, userId);
            }
        } catch (Exception e) {
            log.error("自动填充异常：", e);
        }
    }
    
    /**
     * 获取当前登录用户信息
     *
     * @return 当前登录用户的信息，如果用户未登录则返回 null
     */
    private LoginUser getLoginUser() {
        LoginUser loginUser;
        try {
            loginUser = LoginHelper.getLoginUser();
        } catch (Exception e) {
            log.warn("自动注入警告 => 用户未登录");
            return null;
        }
        return loginUser;
    }
}
