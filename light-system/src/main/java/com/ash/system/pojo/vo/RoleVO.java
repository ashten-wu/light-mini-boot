package com.ash.system.pojo.vo;

import com.ash.common.core.domain.vo.BaseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
* 角色表 VO对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "RoleVO对象", description = "角色表")
public class RoleVO extends BaseVO {

    /**
     * 角色名
     */
    @ApiModelProperty("角色名")
    private String name;

    /**
     * 角色编码
     */
    @ApiModelProperty("角色编码")
    private String code;

    /**
     * 是否启用（0-否、1-是）
     */
    @ApiModelProperty("是否启用（0-否、1-是）")
    private Integer enabled;

    /**
     * 描述
     */
    @ApiModelProperty("描述")
    private String desc;
    
    /**
     * 用户数
     */
    @ApiModelProperty("用户数")
    private Long userCount;
    
    /**
     * 菜单列表
     */
    @ApiModelProperty("菜单列表")
    private List<Long> menuIds;

}
