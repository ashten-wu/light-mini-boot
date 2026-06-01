package com.ash.common.core.domain.login;

import com.ash.common.core.domain.vo.FileInfoSimpleVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 登录对象
 * @author wuzw
 * @since 2025/2/7
 */
@Data
public class LoginUser {
    
    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private Long userId;
    
    /**
     * 用户名称
     */
    @ApiModelProperty("用户名称")
    private String userName;
    
    /**
     * 账号
     */
    @ApiModelProperty("账号")
    private String account;
    
    /**
     * 用户类型
     */
    @ApiModelProperty("用户类型")
    private Integer userType;
    
    /**
     * 最后登录时间
     */
    @ApiModelProperty("最后登录时间")
    private Date lastLoginTime;
    
    /**
     * token 值
     */
    @ApiModelProperty("token")
    private String token;
    
    /**
     * 部门ID
     */
    @ApiModelProperty("部门ID")
    private Long deptId;
    
    /**
     * 部门名称
     */
    @ApiModelProperty("部门名称")
    private String deptName;
    
    /**
     * 角色信息
     */
    @ApiModelProperty("角色信息")
    private List<RoleShort> roles;
    
    /**
     * 当前登录选择的角色
     */
    @ApiModelProperty("当前请求选择的角色")
    private LoginRole currentRole;
    
    /**
     * 头像
     */
    @ApiModelProperty("头像")
    private FileInfoSimpleVO avatar;
}
