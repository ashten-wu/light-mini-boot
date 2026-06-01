package com.ash.common.satoken.domain;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.ash.common.core.constants.UserConstant;
import com.ash.common.core.domain.login.LoginRole;
import com.ash.common.core.domain.login.LoginUser;

/**
 * 登录助手
 * @author wuzw
 * @since 2025/2/7
 */
public class LoginHelper {
    
    /**
     * 登录用户键
     */
    public static final String LOGIN_USER_KEY = "loginUser";
    
    /**
     * 用户ID键
     */
    public static final String USER_KEY = "userId";
    
    /**
     * 用户名称健
     */
    public static final String USER_NAME_KEY = "userName";
    
    /**
     * 部门ID 键
     */
    public static final String DEPT_KEY = "deptId";
    
    /**
     * 部门名称键
     */
    public static final String DEPT_NAME_KEY = "deptName";
    
    /**
     * 登录，会将登录对象保存到 satoken Session 中
     * @param loginUser 登录对象
     * @param model 设备信息
     */
    public static void login(LoginUser loginUser, SaLoginModel model) {
        model = ObjectUtil.defaultIfNull(model, new SaLoginModel());
        StpUtil.login(loginUser.getUserId());
        
        loginUser.setToken(StpUtil.getTokenValue()); // 写入 token 值
        
        // 将登录对象保存到 token Session （每个token值对应一个 session）中
        StpUtil.getTokenSession().set(LOGIN_USER_KEY, loginUser);
    }
    
    /**
     * 获取登录对象
     * @return
     */
    public static LoginUser getLoginUser() {
        SaSession saSeesion = StpUtil.getTokenSession();
        if (ObjectUtil.isNull(saSeesion)) {
            return null;
        }
        
        // 从 token Session 中获取登录对象
        return (LoginUser) saSeesion.get(LOGIN_USER_KEY);
    }
    
    /**
     * 获取某个一token 值的登录对象
     * @param token token 值
     * @return
     */
    public static LoginUser getLoginUser(String token) {
        SaSession saSeesion = StpUtil.getTokenSessionByToken(token);
        if (ObjectUtil.isNull(saSeesion)) {
            return null;
        }
        
        // 从 token Session 中获取登录对象
        return (LoginUser) saSeesion.get(LOGIN_USER_KEY);
    }
    
    /**
     * 设置登录对象
     * <p>将登录对象保存到 token Session （每个token值对应一个 session）中</p>
     * @param loginUser
     */
    public static void setLoginUser(LoginUser loginUser) {
        StpUtil.checkLogin(); // 检查登录
        
        StpUtil.getTokenSession().set(LOGIN_USER_KEY, loginUser);
    }
    
    /**
     * 获取用户id
     */
    public static Long getUserId() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            throw new RuntimeException("用户未登录");
        }
        return loginUser.getUserId();
    }
    
    /**
     * 获取用户账户
     */
    public static String getUsername() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            throw new RuntimeException("用户未登录");
        }
        return loginUser.getUserName();
    }
    
    /**
     * 获取部门ID
     */
    public static Long getDeptId() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            throw new RuntimeException("用户未登录");
        }
        return loginUser.getDeptId();
    }
    
    /**
     * 获取部门名
     */
    public static String getDeptName() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            throw new RuntimeException("用户未登录");
        }
        return loginUser.getDeptName();
    }
    
    /**
     * 获取当前 Token 的扩展信息
     *
     * @param key 键值
     * @return 对应的扩展数据
     */
    private static Object getExtra(String key) {
        try {
            return StpUtil.getExtra(key);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 是否为管理员
     * @return
     */
    public static boolean isAdmin() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            throw new RuntimeException("用户没有登录");
        }
        
        boolean isAdmin = false;
        Long userId = getUserId();
        if (UserConstant.USER_AMIND_ID.equals(userId)) {
           isAdmin = true;
        } else {
            LoginRole currentRole = loginUser.getCurrentRole();
            if (UserConstant.ROLE_ADMIN_CODE.equals(currentRole.getCode())) {
                isAdmin = true;
            }
        }
        return isAdmin;
    }
}
