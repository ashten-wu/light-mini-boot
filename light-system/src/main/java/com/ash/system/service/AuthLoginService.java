package com.ash.system.service;

import com.ash.common.core.domain.login.LoginRole;
import com.ash.common.core.domain.login.LoginUser;
import com.ash.system.pojo.param.AccountLoginParam;
import com.ash.system.pojo.param.WxLoginParam;
import com.ash.system.pojo.param.WxScanLoginParam;

import java.util.Map;

/**
 * 登录认证服务接口
 * @author wuzw
 * @since 2025/2/7
 */
public interface AuthLoginService {
    
    /**
     * 获取密码加密公钥
     * @param isCheckCdoe 是否校验验证码
     * @return
     */
    Map<String, String> getPublicKey(boolean isCheckCdoe);
    
    /**
     * 获取验证码
     * @return
     */
    Map<String, String> getLoginCode();
    
    /**
     * 账号密码登录
     * @param param 登录参数
     * @return
     */
    LoginUser loginByAccount(AccountLoginParam param);
    
    /**
     * 微信授权登录
     * @param param 登录参数
     * @return
     */
    LoginUser loginByWeixin(WxLoginParam param) throws Exception;
    
    /**
     * 前端微信扫码登录
     * @param param 登录参数
     * @return
     */
    LoginUser loginByWeixinScan(WxScanLoginParam param);
    
    /**
     * 构建授权URL（用来前端生成扫码登录的二维码）
     * state 用于防止 CSRF 攻击，可传入随机字符串或前端页面标识
     * @param state
     * @return
     */
    String buildAuthorizationUrl(String state);
    
    /**
     * 绑定微信并登录
     * @param param 登录参数
     * @return
     */
    LoginUser bindingWeixin(WxLoginParam param) throws Exception;
    
    /**
     * 注销登录
     */
    void logout();
    
    /**
     * 注销指定用户
     * @param userId 用户ID
     */
    void logout(Long userId);
    
    /**
     * 切换角色
     * @param roleId 角色ID
     * @return
     */
    LoginRole chooseRole(Long roleId);
}
