package com.ash.system.pojo.dto;

import com.ash.common.core.annotation.EntityField;
import com.ash.common.core.domain.dto.BaseDTO;
import com.ash.common.core.validation.AddGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.List;

/**
* 用户表 DTO对象
* @author Create by generator at 2025/4/15
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "UserDTO对象", description = "用户表")
public class UserDTO extends BaseDTO {

    /**
     * 用户名
     */
    @EntityField
    @ApiModelProperty("用户名")
    private String name;

    /**
     * 账号
     */
    @EntityField
    @ApiModelProperty("账号")
    private String account;
    
    /**
     * 微信openid
     */
    @ApiModelProperty("微信openid")
    private String openId;

    /**
     * 密码
     */
    @EntityField
    @NotBlank(message = "密码不能为空", groups = AddGroup.class)
    @ApiModelProperty("密码")
    private String password;
    
    /**
     * 密码是否加密
     */
    @ApiModelProperty("密码是否加密")
    private Boolean isEncrypt = true;
    
    /**
     * 加密串唯一ID
     */
    @ApiModelProperty("加密串唯一ID")
    private String uuid;

    /**
     * 手机号码
     */
    @EntityField
    @NotBlank(message = "手机号码不能为空", groups = AddGroup.class)
    @ApiModelProperty("手机号码")
    private String phone;

    /**
     * 状态：是否启用
     */
    @EntityField
    @ApiModelProperty("状态：是否启用")
    private Integer enabled;

    /**
     * 头像
     */
    @EntityField
    @ApiModelProperty("头像")
    private Long avatarFileId;

    /**
     * 用户类型（1-协管人员、2-监管单位人员、3-机构安全员、4-机构护工、5-普通用户）
     */
    @EntityField
    @ApiModelProperty("用户类型（1-协管人员、2-监管单位人员、3-机构安全员、4-机构护工、5-普通用户）")
    private Integer type;

    /**
     * 最后登录时间
     */
    @EntityField
    @ApiModelProperty("最后登录时间")
    private Date lastLoginTime;

    /**
     * 序号
     */
    @EntityField
    @ApiModelProperty("序号")
    private Integer sort;
    
    /**
     * 角色ID
     */
    @ApiModelProperty("角色ID集合")
    private List<Long> roleIds;

}
