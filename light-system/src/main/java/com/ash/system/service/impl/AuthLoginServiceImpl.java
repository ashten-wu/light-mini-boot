package com.ash.system.service.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import cn.dev33.satoken.secure.BCrypt;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ash.common.core.domain.R;
import com.ash.common.core.domain.login.LoginRole;
import com.ash.common.core.domain.login.LoginUser;
import com.ash.common.core.exception.LoginException;
import com.ash.common.core.exception.WxLoginException;
import com.ash.common.satoken.domain.LoginHelper;
import com.ash.common.web.properties.WxOpenProperties;
import com.ash.system.entity.User;
import com.ash.system.event.LoginSuccessEvent;
import com.ash.system.pojo.param.AccountLoginParam;
import com.ash.system.pojo.param.WxLoginParam;
import com.ash.system.pojo.param.WxScanLoginParam;
import com.ash.system.pojo.vo.UserVO;
import com.ash.system.service.AuthLoginService;
import com.ash.system.service.RoleService;
import com.ash.system.service.UserService;
import com.ash.system.util.CryptionUtil;
import com.ash.system.util.VerifyCodeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 登录认证服务实现类
 * @author wuzw
 * @since 2025/2/7
 */
@Service
@Slf4j
public class AuthLoginServiceImpl implements AuthLoginService {
    
    @Autowired
    private VerifyCodeUtil verifyCodeUtil;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private RoleService roleService;
    
    @Autowired
    private ApplicationContext applicationContext;
    
    @Autowired
    private CryptionUtil cryptionUtil;
    
    @Autowired
    private WxMaService wxMaService;
    
    @Autowired
    private WxOpenProperties wxOpenProperties;
    
    /**
     * 获取密码加密公钥
     * @param isCheckCdoe 是否校验验证码
     * @return
     */
    @Override
    public Map<String, String> getPublicKey(boolean isCheckCdoe) {
        String uuid = UUID.randomUUID().toString(); // 唯一ID
        
        // 构建公钥密钥串，且存储到 redis 中
        Map<String, String> map = cryptionUtil.buildRsaPublicKey(uuid);
        if (isCheckCdoe) {
            Map<String, String> codeMap = verifyCodeUtil.buildVerifyCode(uuid);
            map.putAll(codeMap);
        }
        
        return map;
    }
    
    /**
     * 获取验证码
     * @return
     */
    @Override
    public Map<String, String> getLoginCode() {
        String uuid = UUID.randomUUID().toString();
        
        // 响应数据
        Map<String, String> res = new HashMap<>();
        res.put("uuid", uuid);
        
        Map<String, String> map = verifyCodeUtil.buildVerifyCode(uuid);
        res.putAll(map);
        
        return res;
    }
    
    /**
     * 根据账号登录
     * @param param 登录参数
     * @return
     */
    @Override
    public LoginUser loginByAccount(AccountLoginParam param) {
        Boolean isEncrypt = param.getIsEncrypt();
        Boolean isCheckCode = param.getIsCheckCode();
        String uuid = param.getUuid();
        
        if (isEncrypt || isCheckCode) {
            Assert.notBlank(uuid, "唯一id不能为空");
        }
        
        // 校验验证码
        if(isCheckCode){
            verifyCodeUtil.checkVerifyCode(uuid, param.getCode());
        }
        
        // 获取用户信息
        User user = userService.getUserByAccount(param.getAccount());
        checkUser(user);
        
        String password = param.getPassword();
        
        // 如果加密要进行解密
        if(isEncrypt) {
            password = cryptionUtil.decryptRsaPassword(password, uuid);
        }
        
        // 密码校验
        if (!BCrypt.checkpw(password, user.getPassword())) {
            throw new LoginException("密码错误");
        }
        
        // 进行登录
        LoginUser loginUser = doLogin(user, param.getDeviceType());
        
        // 发布登录成功事件
        LoginSuccessEvent event = new LoginSuccessEvent(user.getId());
        applicationContext.publishEvent(event);
        
        return loginUser;
    }
    
    /**
     * 微信授权登录
     * @param param 登录参数
     * @return
     */
    @Override
    public LoginUser loginByWeixin(WxLoginParam param) throws Exception {
        String loginCode = param.getLoginCode();
        if (StrUtil.isBlank(loginCode)) {
            throw new LoginException("登录凭证不能为空");
        }
        
        try {
            WxMaUserService wxMaUserService = wxMaService.getUserService(); // 微信用户服务
            WxMaJscode2SessionResult sessionInfo = wxMaUserService.getSessionInfo(param.getLoginCode());
            String openid = sessionInfo.getOpenid(); // 获取 openid
            
            User user = userService.getUserByOpenId(openid); // 根据 openid 获取用户
            if (user == null) {
                throw new WxLoginException("微信没有绑定账号", R.WX_NO_BINDING);
            }
            
            checkUser(user);
            
            LoginUser loginUser = doLogin(user, param.getDeviceType());
            applicationContext.publishEvent(new LoginSuccessEvent(user.getId()));
            
            return loginUser;
        } finally {
            WxMaConfigHolder.remove();
        }
    }
    
    /**
     * 前端微信扫码登录
     * @param param 登录参数
     * @return
     */
    @Override
    public LoginUser loginByWeixinScan(WxScanLoginParam param) {
        validateWxOpenConfig();
        
        String code = param.getCode();
        String state = param.getState();
        
        if (code == null || code.isEmpty()) {
            throw new LoginException("微信授权失败：未获取到 code");
        }
        
        // 1. 验证 state (防止 CSRF)，实际生产中需比对 session 或 redis 中的 state
        if (state == null || state.isEmpty()) {
            throw new LoginException("微信授权失败：未获取到 state");
        }
        
        // 2. 调用微信接口换取 access_token 和 openid
        // 接口地址：https://api.weixin.qq.com/sns/oauth2/access_token?appid=APPID&secret=SECRET&code=CODE&grant_type=authorization_code
        String tokenUrl = StrUtil.format(
                "https://api.weixin.qq.com/sns/oauth2/access_token?appid={}&secret={}&code={}&grant_type=authorization_code",
                wxOpenProperties.getAppid(),
                wxOpenProperties.getSecret(),
                code
        );
        
        String tokenResponse = HttpUtil.get(tokenUrl);
        JSONObject tokenJson = JSONUtil.parseObj(tokenResponse);
        
        if (tokenJson.containsKey("errcode")) {
            throw new LoginException("微信授权失败：" + tokenJson.getStr("errmsg"));
        }
        
        // 获取 access_token 和 openid
        String accessToken = tokenJson.getStr("access_token");
        String openId = tokenJson.getStr("openid");
        
        User user = userService.getUserByOpenId(openId);
        if (user == null) {
            // 3. 如果没有账号，获取用户详细信息 (昵称、头像等)进行创建
            // 接口地址：https://api.weixin.qq.com/sns/userinfo?access_token=ACCESS_TOKEN&openid=OPENID
            String userInfoUrl = StrUtil.format(
                    "https://api.weixin.qq.com/sns/userinfo?access_token={}&openid={}",
                    accessToken,
                    openId
            );
            String userInfoResponse = HttpUtil.get(userInfoUrl);
            JSONObject userInfoJson = JSONUtil.parseObj(userInfoResponse);
            
            if (userInfoJson.containsKey("errcode")) {
                throw new LoginException("获取用户信息失败：" + userInfoJson.getStr("errmsg"));
            }
            
            String nickname = userInfoJson.getStr("nickname"); // 昵称
            String unionId = userInfoJson.getStr("unionid"); // 唯一ID
            String userUniqueKey = (unionId != null) ? unionId : openId;
            
            UserVO userVO = userService.registerWxScanUser(nickname, userUniqueKey, openId);
            user = BeanUtil.copyProperties(userVO, User.class);
        }
        
        checkUser(user);
        
        LoginUser loginUser = doLogin(user, param.getDeviceType());
        applicationContext.publishEvent(new LoginSuccessEvent(user.getId()));
        
        return loginUser;
    }
    
    /**
     * 构建微信授权登录地址
     * state 用于防止 CSRF 攻击，可传入随机字符串或前端页面标识
     * @param state
     * @return
     */
    @Override
    public String buildAuthorizationUrl(String state) {
        try {
            String redirectUrl = wxOpenProperties.getRedirectUrl();
            String appid = wxOpenProperties.getAppid();
            String encodedRedirectUri = URLEncoder.encode(redirectUrl, StandardCharsets.UTF_8.toString());
            
            // scope 为 snsapi_login 表示网页授权登录
            // 前端通过这个连接生成二维码，打开后获取 code 后，重定向到 redirect_uri 中，后续需要携带 code 和 state 请求登录接口
            return StrUtil.format(
                    "https://open.weixin.qq.com/connect/qrconnect?appid=%s&redirect_uri={}&response_type=code&scope=snsapi_login&state={}#wechat_redirect",
                    appid,
                    encodedRedirectUri,
                    state != null ? state : "default_state"
            );
        } catch (Exception e) {
            throw new RuntimeException("构建微信授权链接失败", e);
        }
    }
    
    /**
     * 微信绑定用户并登录
     * @param param 登录参数
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginUser bindingWeixin(WxLoginParam param) throws Exception {
        String phoneCode = param.getPhoneCode();
        if (StrUtil.isBlank(phoneCode)) {
            throw new LoginException("手机验证码不能为空");
        }
        
        try {
            WxMaUserService wxMaUserService = wxMaService.getUserService();
            WxMaPhoneNumberInfo phoneNoInfo = wxMaUserService.getPhoneNoInfo(phoneCode); // 手机号码信息
            String phoneNumber = phoneNoInfo.getPhoneNumber(); // 手机号码
            if (StrUtil.isBlank(phoneNumber)) {
                throw new LoginException("手机号码获取失败");
            }
            // 获取微信 session 信息
            WxMaJscode2SessionResult sessionInfo = wxMaUserService.getSessionInfo(param.getLoginCode());
            String openid = sessionInfo.getOpenid();
            
            User user = userService.getUserByPhone(phoneNumber);
            if (user == null) {
                // 注册用户，角色为普通用户
                UserVO userVO = userService.registerWxUser(phoneNumber, openid);
                user = BeanUtil.copyProperties(userVO, User.class);
            } else {
                User newUser = new User();
                newUser.setId(user.getId());
                newUser.setOpenId(openid); // 将 opennid 和用户绑定
                userService.updateById(newUser);
            }
            
            // 执行登录
            LoginUser loginUser = doLogin(user, param.getDeviceType());
            
            // 登录成功事件
            applicationContext.publishEvent(new LoginSuccessEvent(user.getId()));
            
            return loginUser;
        } finally {
            // 清理 ThreadLocal 中存储的微信小程序配置信息，以避免资源泄漏和线程安全问题。
            WxMaConfigHolder.remove();
        }
    }
    
    /**
     * 登录检查
     * @param user 用户
     */
    private void checkUser(User user) {
        Optional.ofNullable(user).orElseThrow(() -> new LoginException("用户不存在"));
        if (!user.isEnable()) {
            throw new LoginException("用户被禁用");
        }
    }
    
    /**
     * 校验微信开放平台配置
     */
    private void validateWxOpenConfig() {
        if (StrUtil.hasBlank(wxOpenProperties.getAppid(), wxOpenProperties.getSecret())) {
            throw new WxLoginException("微信扫码登录配置不完整");
        }
    }
    
    /**
     * 执行登录
     * @param user 用户
     * @param deviceType 设备类型
     * @return
     */
    private LoginUser doLogin(User user, String deviceType) {
        SaLoginModel saLoginModel = new SaLoginModel();
        saLoginModel.setDevice(deviceType)
                .setIsLastingCookie(false)
                .setIsWriteHeader(false); // 不将 token 写入响应体
        
        LoginUser loginUser = userService.getLoginUser(user);
        
        // 进行登录
        LoginHelper.login(loginUser, saLoginModel);
        
        return loginUser;
    }
    
    /**
     * 注销登录
     */
    @Override
    public void logout() {
        // 获取当前登录对象
        StpUtil.logout();
    }
    
    /**
     * 注销指定用户的所有登录
     * @param userId 用户ID
     */
    @Override
    public void logout(Long userId) {
        StpUtil.logout(userId);
    }
    
    /**
     * 登录用户切换角色
     * @param roleId 角色ID
     * @return
     */
    @Override
    public LoginRole chooseRole(Long roleId) {
        LoginUser loginUser = LoginHelper.getLoginUser();
        if (ObjectUtil.isNotNull(loginUser)) {
            LoginRole loginRoleVo = roleService.getLoginRole(roleId);
            loginUser.setCurrentRole(loginRoleVo);
            
            // 重新设置登录对象
            LoginHelper.setLoginUser(loginUser);
            
            return loginRoleVo;
        }
        
        return null;
    }
}
