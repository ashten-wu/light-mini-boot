package com.ash.common.core.domain;

import cn.hutool.core.util.StrUtil;
import lombok.Data;

/**
 * 进度信息
 * @author wuzw
 * @since 2025/12/11
 */
@Data
public class Progress {
    
    /**
     * 任务ID
     */
    private String taskId;
    
    /**
     * 进度状态
     */
    private String status;
    
    /**
     * 进度的百分比
     */
    private Integer percentage;
    
    /**
     * 进度日志信息
     */
    private String logs;
    
    /**
     * 添加进度
     * @param percentage
     */
    public void addPercentage(Integer percentage) {
        if (this.percentage == null) {
            this.percentage = 0;
        }
        this.percentage += percentage;
    }
    
    /**
     * 添加日志
     * @param log
     */
    public void addLog(String log) {
        if (StrUtil.isBlank(this.logs)) {
            this.logs = "";
        }
        this.logs += log + "\n";
    }
}
