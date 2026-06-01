package com.ash.system.export.execel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

/**
 * 用户的 Excel 对象
 * @author wuzw
 * @since 2025/12/24
 */
@Data
public class UserExcel {
    
    /**
     * 用户名
     */
    @ExcelProperty(value = "用户名", index = 0)
    private String name;
    
    /**
     * 账号
     */
    @ExcelProperty(value = "账号", index = 1)
    private String account;
    
    /**
     * 微信openid
     */
    @ExcelProperty(value = "微信openid", index = 2)
    private String openId;
    
    /**
     * 手机号码
     */
    @ExcelProperty(value = "手机号码", index = 3)
    private String phone;
}
