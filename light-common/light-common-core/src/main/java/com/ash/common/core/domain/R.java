package com.ash.common.core.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * @author Create by whz at 2023/7/6
 */
@ApiModel("响应对象")
public class R<T> implements Serializable {
    
    private static final long serialVersionUID = 5736690076218841100L;

    public static final Integer SUCCESS = 200; // 请求成功
    
    public static final Integer SUCCESS_NO_CONTENT = 204; // 请求成功，但业务逻辑错误
    
    public static final Integer SUCCESS_CODE_OUT_TIEM = 210; // 请求成功，但是数据过期
    
    public static final Integer ERROR = 500; // 请求异常
    public static final Integer UNAUTHORIZED = 401; // 未认证
    public static final Integer NO_PERMISSION = 403; // 无权限
    public static final Integer USER_NOT_FOUND = 450; // 用户不存在
    public static final Integer LIMIT_LOGIN = 451; // 账号限制登录
    
    public static final Integer WX_NO_BINDING = 4011; // 账号没有绑定微信
    
    
    @ApiModelProperty("响应状态码")
    private Integer code;

    @ApiModelProperty("提示信息")
    private String msg;

    @ApiModelProperty("响应数据")
    private T data;

    public R() {}

    public R(Integer code, String msg, T data) {
        this.msg = msg;
        this.data = data;
        this.code = code;
    }

    public static <T> R<T> ok() {
        return new R<>(SUCCESS, "操作成功", null);
    }

    public static <T> R<T> ok(String msg) {
        return new R<>(SUCCESS, msg, null);
    }

    public static <T> R<T> ok(String msg, T data) {
        return new R<>(SUCCESS, msg, data);
    }

    public static <T> R<T> ok(T data) {
        return new R<>(SUCCESS, "操作成功", data);
    }

    public static <T> R<T> error(String msg) {

        return new R<>(ERROR, msg, null);
    }

    public static <T> R<T> error(Integer code, String msg) {
        return new R<>(code, msg, null);
    }

    public static <T> R<T> error(String msg, T obj) {
        return new R<>(ERROR, msg, obj);
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
