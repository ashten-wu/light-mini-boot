package com.ash.system.pojo.vo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.ash.common.core.domain.vo.BaseVO;
import com.ash.common.web.util.RequestUtil;
import com.ash.system.entity.FileInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* 文件信息表 VO对象
* @author Create by generator at 2025/4/17
*/
@Getter
@Setter
@ToString(callSuper = true)
@ApiModel(value = "FileInfoVO对象", description = "文件信息表")
public class FileInfoVO extends BaseVO {

    /**
     * 文件名
     */
    @ApiModelProperty("文件名")
    private String name;

    /**
     * 文件md5
     */
    @ApiModelProperty("文件md5")
    private String md5;

    /**
     * 文件大小（bit）
     */
    @ApiModelProperty("文件大小（bit）")
    private Long size;

    /**
     * 文件类型
     */
    @ApiModelProperty("文件类型")
    private String type;

    /**
     * 媒体类型
     */
    @ApiModelProperty("媒体类型")
    private String mimeType;

    /**
     * 文件地址
     */
    @ApiModelProperty("文件地址")
    private String url;
    
    /**
     * 初始化，将 url 转换为 完整地址
     * @param fileInfo
     */
    public FileInfoVO(FileInfo fileInfo) {
        BeanUtil.copyProperties(fileInfo, this);
        
        if(StrUtil.isNotBlank(this.url)) {
            // 去掉头部 /
            if(this.url.startsWith("/")) {
                this.url = this.url.substring(1);
            }
            
            // 图片地址加上域名
            this.url = this.url.startsWith("http") || this.url.endsWith("https") ? this.url : RequestUtil.getViewPrefix() + this.url;
        }
    }
}
