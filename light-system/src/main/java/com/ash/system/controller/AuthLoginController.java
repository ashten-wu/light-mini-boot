package com.ash.system.controller;

import com.ash.common.core.domain.R;
import com.ash.common.core.domain.login.LoginRole;
import com.ash.common.core.domain.login.LoginUser;
import com.ash.system.pojo.param.AccountLoginParam;
import com.ash.system.pojo.param.WxLoginParam;
import com.ash.system.pojo.param.WxScanLoginParam;
import com.ash.system.service.AuthLoginService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 登录认证
 * @author wuzw
 * @since 2025/2/7
 */
@Api(tags = "登录认证")
@RestController
@RequestMapping("/auth")
public class AuthLoginController {
    
    @Autowired
    private AuthLoginService authLoginService;
    
    /**
     * 获取公钥
     * @return
     */
    @ApiOperation("获取公钥")
    @GetMapping("/login/getPublicKey")
    public R<Map<String, String>> getPublicKey(@RequestParam(value = "checkCode", defaultValue = "false", required = false) boolean checkCode) {
        return R.ok("获取成功", authLoginService.getPublicKey(checkCode));
    }
    
    /**
     * 获取验证码
     * @return
     */
    @ApiOperation("获取验证码")
    @GetMapping("/login/getLoginCode")
    public R<Map<String, String>> getLoginCode() {
        return R.ok("获取成功", authLoginService.getLoginCode());
    }
    
    /**
     * 账号密码登录
     * @param param 登录参数
     * @return
     */
    @ApiOperation("账号密码登录")
    @PostMapping("/login/account")
    public R<LoginUser> loginByAccount(@Validated @RequestBody AccountLoginParam param) {
        LoginUser loginUser = authLoginService.loginByAccount(param);
        return R.ok("登录成功", loginUser);
    }
    
    /**
     * 微信登录
     * @param param 登录参数
     * @return
     */
    @ApiOperation("微信登录")
    @PostMapping("/login/weixin")
    public R<LoginUser> loginByWeixin(@Validated @RequestBody WxLoginParam param) throws Exception {
        return R.ok("登录成功", authLoginService.loginByWeixin(param));
    }
    
    /**
     * 前端微信扫码登录
     * @param param 登录参数
     * @return
     */
    @ApiOperation("前端微信扫码登录")
    @PostMapping("/login/weixinScan")
    public R<LoginUser> loginByWeixinScan(@Validated @RequestBody WxScanLoginParam param) {
        return R.ok("登录成功", authLoginService.loginByWeixinScan(param));
    }
    
    /**
     * 微信绑定并登录
     * @param param 登录参数
     * @return
     */
    @ApiOperation("微信绑定并登录")
    @PostMapping("/login/bindingWeixin")
    public R<LoginUser> bindingWeixin(@Validated @RequestBody WxLoginParam param) throws Exception {
        return R.ok("登录成功", authLoginService.bindingWeixin(param));
    }
    
    /**
     * 注销
     * @return
     */
    @ApiOperation("注销")
    @PostMapping("/logout")
    public R logout() {
        authLoginService.logout();
        return R.ok("注销成功");
    }
    
    /**
     * 注销指定用户
     * @param userId 用户ID
     * @return
     */
    @ApiOperation("注销指定用户")
    @PostMapping("/logout/{userId}")
    public R logout(@ApiParam("用户ID") @PathVariable Long userId) {
        authLoginService.logout(userId);
        return R.ok("注销成功");
    }
    
    /**
     * 切换角色
     * @param roleId 角色ID
     * @return
     */
    @ApiOperation("切换角色")
    @PutMapping("/chooseRole/{roleId}")
    public R<LoginRole> chooseRole(@ApiParam("角色ID") @PathVariable Long roleId) {
        return R.ok("切换成功", authLoginService.chooseRole(roleId));
    }
}
