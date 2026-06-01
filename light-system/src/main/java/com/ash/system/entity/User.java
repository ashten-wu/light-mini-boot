package com.ash.system.entity;

import com.ash.common.mybatis.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 用户表
* @author Create by generator at 2025/4/15
*/
@Getter
@Setter
@ToString(callSuper = true)
@TableName("sys_user")
@ApiModel(value = "User对象", description = "用户表")
public class User extends BaseEntity {

    /**
     * 用户名
     */
    @TableField("`name`")
    private String name;

    /**
     * 账号
     */
    @TableField("`account`")
    private String account;
    
    /**
     * 微信openid
     */
    @TableField("open_id")
    private String openId;

    /**
     * 密码
     */
    @TableField("`password`")
    private String password;

    /**
     * 手机号码
     */
    @TableField("phone")
    private String phone;

    /**
     * 状态：是否启用
     */
    @TableField("enabled")
    private Integer enabled;

    /**
     * 头像
     */
    @TableField("avatar_file_id")
    private Long avatarFileId;

    /**
     * 用户类型
     */
    @TableField("`type`")
    private Integer type;

    /**
     * 最后登录时间
     */
    @TableField("last_login_time")
    private Date lastLoginTime;

    /**
     * 序号
     */
    @TableField("sort")
    private Integer sort;
    
    /**
     * 是否启用
     * @return
     */
    @JsonIgnore
    public Boolean isEnable() {
        return enabled.equals(1);
    }

}
