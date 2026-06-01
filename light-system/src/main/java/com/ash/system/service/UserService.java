package com.ash.system.service;

import com.ash.common.core.domain.login.LoginUser;
import com.ash.system.entity.User;
import com.ash.common.mybatis.service.BaseService;
import com.ash.system.pojo.dto.UserDTO;
import com.ash.system.pojo.param.ModifyPasswordParam;
import com.ash.system.pojo.query.UserQuery;
import com.ash.system.pojo.vo.UserVO;

import java.util.List;

/**
* 用户表 服务类
* @author Create by generator at 2025/4/15
*/
public interface UserService extends BaseService<User, UserDTO, UserVO, UserQuery> {
    
    /**
     * 批量只更新用户信息
     * @param users 用户集合
     */
    void updateBatch(List<User> users);
    
    /**
     * 修改密码
     * @param id
     * @param password
     */
    void updatePassword(ModifyPasswordParam param);
    
    /**
     * 根据账号查询多个用户
     * @param accounts 多个账号
     * @return
     */
    public List<User> listUserByAccount(List<String> accounts);
    
    /**
     * 根据账号获取用户信息
     * @param account 账号
     * @return
     */
    public User getUserByAccount(String account);
    
    /**
     * 更具账号获取用户VO信息
     * @param account 账号
     * @return
     */
    public UserVO getUserVoByAccount(String account);
    
    /**
     * 获取登录用户信息
     * @param user
     * @return
     */
    public LoginUser getLoginUser(User user);
    
    /**
     * 根据手机号获取用户信息
     * @param phone 手机号
     * @return
     */
    public User getUserByPhone(String phone);
    
    /**
     * 根据微信openId 查询用户
     * @param openId 微信 openId
     * @return
     */
    public User getUserByOpenId(String openId);
    
    /**
     * 切换启用状态
     * @param id 用户ID
     */
    public void  switchEnable(Long id);
    
    /**
     * 获取新的登录用户信息（修改角色或者用户时使用）
     * @return
     */
    public LoginUser getNewLoginUser();
    
    /**
     * 根据微信手机号码注册用户
     * @param phone 手机号码
     * @param openId
     * @return
     */
    public UserVO registerWxUser(String phone, String openId);
    
    /**
     * 微信扫码注册用户
     * @param nickname 昵称
     * @param userUniqueKey 唯一key 作账号
     * @param openId 微信 openId
     * @return
     */
    public UserVO registerWxScanUser(String nickname, String userUniqueKey, String openId);
}
