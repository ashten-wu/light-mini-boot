package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
* 用户表 VO对象
* @author Create by generator at 2025/4/15
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "UserVO对象", description = "用户表")
public class UserVO extends BaseVO {

    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    private String name;

    /**
     * 账号
     */
    @ApiModelProperty("账号")
    private String account;

    /**
     * 密码
     */
    @ApiModelProperty("密码")
    private String password;

    /**
     * 手机号码
     */
    @ApiModelProperty("手机号码")
    private String phone;

    /**
     * 状态：是否启用
     */
    @ApiModelProperty("状态：是否启用")
    private Boolean enabled;
    
    /**
     * 头像文件ID
     */
    @ApiModelProperty("头像文件ID")
    private Long avatarFileId;
    
    /**
     * 头像文件信息
     */
    @ApiModelProperty("头像文件信息")
    private FileInfoVO avatarFile;

    /**
     * 用户类型（1-协管人员、2-监管单位人员、3-机构安全员、4-机构护工、5-普通用户）
     */
    @ApiModelProperty("用户类型（1-协管人员、2-监管单位人员、3-机构安全员、4-机构护工、5-普通用户）")
    private Integer type;

    /**
     * 最后登录时间
     */
    @ApiModelProperty("最后登录时间")
    private Date lastLoginTime;

    /**
     * 序号
     */
    @ApiModelProperty("序号")
    private Integer sort;
    
    /**
     * 角色ID
     */
    @ApiModelProperty("角色ID集合")
    private Collection<Long> roleIds;

}
