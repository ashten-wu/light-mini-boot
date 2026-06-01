package com.ash.system.service.impl;

import cn.dev33.satoken.secure.BCrypt;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ash.common.core.constants.UserConstant;
import com.ash.common.core.domain.login.LoginRole;
import com.ash.common.core.domain.login.LoginUser;
import com.ash.common.core.domain.login.RoleShort;
import com.ash.common.core.domain.vo.FileInfoSimpleVO;
import com.ash.common.core.enums.YesOrNoEnum;
import com.ash.common.core.exception.TipException;
import com.ash.common.core.util.ImageUtil;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.ash.common.satoken.domain.LoginHelper;
import com.ash.system.entity.Role;
import com.ash.system.entity.User;
import com.ash.system.mapper.UserMapper;
import com.ash.system.pojo.dto.UserDTO;
import com.ash.system.pojo.param.ModifyPasswordParam;
import com.ash.system.pojo.query.UserQuery;
import com.ash.system.pojo.vo.FileInfoVO;
import com.ash.system.pojo.vo.UserVO;
import com.ash.system.service.FileInfoService;
import com.ash.system.service.RoleService;
import com.ash.system.service.UserRoleService;
import com.ash.system.service.UserService;
import com.ash.system.util.CryptionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
* 用户表 服务实现类
* @author Create by generator at 2025/4/15
*/
@Service
public class UserServiceImpl extends BaseServiceImpl<UserMapper, User, UserDTO, UserVO, UserQuery> implements UserService {
    
    @Autowired
    private FileInfoService fileInfoService;
    
    @Autowired
    private UserRoleService userRoleService;
    
    @Autowired
    private RoleService roleService;
    
    @Autowired
    private CryptionUtil cryptionUtil;
    
    @Autowired
    private ImageUtil imageUtil;
    
    /**
     * 新增用户前处理
     * @param dto 传输对象
     * @return
     */
    @Override
    public UserDTO beforeAddHandler(UserDTO dto) {
        String password = dto.getPassword();
        if(StrUtil.isNotBlank(password)) {
            // 如果加密了要解密
            if(dto.getIsEncrypt()) {
                password = cryptionUtil.decryptRsaPassword(password, dto.getUuid());
            }
            
            // 对密码进行加密存储
            dto.setPassword(BCrypt.hashpw(password));
        }
        
        Integer enabled = dto.getEnabled();
        if(enabled == null) {
            // 默认启用
            dto.setEnabled(YesOrNoEnum.YES.getValue());
        }
        
        String account = dto.getAccount();
        if(StrUtil.isNotBlank(account)) {
            User user = this.getUserByAccount(account);
            if(user != null) {
                throw new TipException("账号已存在，请重新填写");
            }
        }
        
        String phone = dto.getPhone();
        if(StrUtil.isNotBlank(phone)) {
            User user = this.getUserByPhone(phone);
            if(user != null) {
                throw new TipException("手机号已存在，请重新填写");
            }
        }
        
        return dto;
    }
    
    /**
     * 更新前的一些处理
     * @param dto 传输对象
     * @return
     */
    @Override
    public UserDTO beforeUpdateHandler(UserDTO dto) {
        UserDTO userDTO = super.beforeUpdateHandler(dto);
        
        Long id = dto.getId();
        User user = this.getById(id);
        
        if(ObjectUtil.isNull(user)) {
            throw new TipException("用户不存在");
        }
        
        String password = userDTO.getPassword();
        if(StrUtil.isNotBlank(password)) {
            // 如果加密了要解密
            if(dto.getIsEncrypt()) {
                password = cryptionUtil.decryptRsaPassword(password, dto.getUuid());
            }
            
            // 对密码进行加密存储
            userDTO.setPassword(BCrypt.hashpw(password));
        }
        
        // 如果账号做了修改
        String oldAccount = user.getAccount();
        String account = userDTO.getAccount();
        if(!StrUtil.equals(oldAccount, account)) {
            User u = this.getUserByAccount(account);
            if(u != null) {
                throw new TipException("账号已存在，请重新填写");
            }
        }
        
        // 如果手机号做了修改
        String oldPhone = user.getPhone();
        String phone = userDTO.getPhone();
        if(!StrUtil.equals(oldPhone, phone)) {
            User u = this.getUserByPhone(phone);
            if(u != null) {
                throw new TipException("手机号已存在，请重新填写");
            }
        }
        
        return userDTO;
    }
    
    
    /**
     * 查询后的一些处理
     * @param entity 实体
     * @return
     */
    @Override
    public UserVO afterQueryHandler(User entity) {
        UserVO userVO = super.afterQueryHandler(entity);
        
        // 获取头像文件信息
        Long avatarFileId = entity.getAvatarFileId();
        if(avatarFileId != null) {
            FileInfoVO fileInfoVo = fileInfoService.getFileInfoById(avatarFileId);
            userVO.setAvatarFile(fileInfoVo);
        }
        
        // 获取角色ID
        Set<Long> roleIds = userRoleService.listRoleIdsByUserId(entity.getId());
        userVO.setRoleIds(roleIds);
        
        return userVO;
    }
    
    @Override
    public List<UserVO> afterQueryHandler(List<User> list) {
        // 收集附件ID
        List<Long> fileIds = list.stream().map(User :: getAvatarFileId).collect(Collectors.toList());
        
        // 获取file 所有对象
        List<FileInfoVO> fileInfos = fileInfoService.getFileInfoByIds(fileIds);
        Map<Long, FileInfoVO> fileMap = fileInfos.stream().collect(Collectors.toMap(f -> f.getId(), f -> f));
        
        List<UserVO> vos = list.stream().map(l -> {
            UserVO userVO = BeanUtil.copyProperties(l, UserVO.class);
            Long avatarFileId = l.getAvatarFileId();
            if (avatarFileId != null && CollectionUtil.isNotEmpty(fileMap)) {
                FileInfoVO fileInfoVO = fileMap.get(avatarFileId);
                userVO.setAvatarFile(fileInfoVO);
            }
            return userVO;
        }).collect(Collectors.toList());
        
        return vos;
    }
    
    /**
     * 新增后的一些处理
     * @param entity 实体
     * @param dto 传输对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void afterAddHandler(User entity, UserDTO dto) {
        // 添加用户角色关联关系
        userRoleService.addBatchForUser(entity.getId(), dto.getRoleIds());
    }
    
    /**
     * 更新后一些处理
     * @param rawEntity 原始实体
     * @param newEntity 新的实体
     * @param dto 传输对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void afterUpdateHandler(User rawEntity, User newEntity, UserDTO dto) {
        // 修改用户角色关联关系
        List<Long> roleIds  = dto.getRoleIds();
        if(CollectionUtil.isNotEmpty(roleIds)) {
            userRoleService.updateBatchForUser(newEntity.getId(), roleIds);
        }
    }
    
    /**
     * 删除后的一些处理
     * @param entity 被删除的实体
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void afterDeleteHandler(User entity) {
        // 删除用户角色关联关系
        userRoleService.deleteByUserId(entity.getId());
    }
    
    /**
     * 批量更新用户
     * @param users 用户集合
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBatch(List<User> users) {
        List<User> updateUsers = new ArrayList<>(); // 存储新增的用户
        
        final int BATCH_SIZE = 100; // 每次分割数量
        final int BATCH_OPERATION_THRESHOLD = 1000; // 新增或更新数据长度超过1000就执行操作
        
        for (int i = 0; i < users.size(); i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, users.size());
            // 收集账号，用来查询该账号是否已有用户
            List<String> userAccounts = users.subList(i, end).stream().map(User::getAccount).collect(Collectors.toList());
            List<User> allUser = this.listUserByAccount(userAccounts);
            Map<String, User> userMap = allUser.stream().collect(Collectors.toMap(u -> u.getAccount(), v -> v));
            // 构建用户
            for (int j = i; j < end; j++) {
                User user = users.get(j);
                User oldUser = userMap.get(user.getAccount());
                if (oldUser != null) {
                    oldUser.setPhone(user.getPhone());
                    oldUser.setName(user.getName());
                    updateUsers.add(oldUser);
                }
                // 每一千条写入数据库
                if (updateUsers.size() >= BATCH_OPERATION_THRESHOLD) {
                    this.updateBatchById(updateUsers); // 创建用户
                    updateUsers.clear();
                }
            }
        }
        // 批量新增用户
        if (CollectionUtil.isNotEmpty(updateUsers)) {
            this.updateBatchById(updateUsers);
        }
    }
    
    /**
     * 修改密码
     * @param param
     */
    @Override
    public void updatePassword(ModifyPasswordParam param) {
        String password = param.getPassword();
        Boolean isEncrypt = param.getIsEncrypt();
        if (isEncrypt) {
            // 如果前端是加密传输，需要解密
            password = cryptionUtil.decryptRsaPassword(password, param.getUuid());
        }
        
        // 密码加密
        password = BCrypt.hashpw(password);
        
        // 修改密码
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, param.getId())
                .set(User::getPassword, password);
        this.update(updateWrapper);
    }
    
    /**
     * 根据账号查询多个用户
     * @param accounts 多个账号
     * @return
     */
    @Override
    public List<User> listUserByAccount(List<String> accounts) {
        if(CollectionUtil.isEmpty(accounts)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(User :: getAccount, accounts);
        
        return list(queryWrapper);
    }
    
    /**
     * 根据账号获取用户信息
     * @param account 账号
     * @return
     */
    @Override
    public User getUserByAccount(String account) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User :: getAccount, account);
        User user = getOne(queryWrapper, false);
        return user;
    }
    
    @Override
    public UserVO getUserVoByAccount(String account) {
        User user = getUserByAccount(account);
        
        return this.afterQueryHandler(user);
    }
    
    /**
     * 根据手机号获取用户信息
     * @param phone 手机号
     * @return
     */
    @Override
    public User getUserByPhone(String phone) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User :: getPhone, phone);
        
        return getOne(queryWrapper, false);
    }
    
    /**
     * 根据微信openId 查询用户
     * @param openId 微信 openId
     * @return
     */
    @Override
    public User getUserByOpenId(String openId) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User :: getOpenId, openId);
        return getOne(queryWrapper, false);
    }
    
    /**
     * 获取登录用户信息
     * @param user
     * @return
     */
    @Override
    public LoginUser getLoginUser(User user) {
        UserVO userVO = this.afterQueryHandler(user);
        List<Long> roleIds = new ArrayList<>(userVO.getRoleIds());
        
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(userVO.getId());
        loginUser.setUserName(userVO.getName());
        loginUser.setAccount(userVO.getAccount());
        loginUser.setLastLoginTime(userVO.getLastLoginTime());
        loginUser.setUserType(userVO.getType());
        
        
        // 头像信息
        loginUser.setAvatar(BeanUtil.copyProperties(userVO.getAvatarFile(), FileInfoSimpleVO.class));
        
        if(CollectionUtil.isNotEmpty(roleIds)) {
            List<Role> roles = roleService.listByIds(roleIds);
            List<RoleShort> roleShorts = BeanUtil.copyToList(roles, RoleShort.class);
            loginUser.setRoles(roleShorts);
            
            // 获取角色信息
            Long firstRoleId = roleShorts.get(0).getId();
            LoginRole loginRoleVo = roleService.getLoginRole(firstRoleId);
            
            loginUser.setCurrentRole(loginRoleVo);
        }
        
        return loginUser;
    }
    
    /**
     * 切换启用状态
     * @param id 用户ID
     */
    @Override
    public void switchEnable(Long id) {
        User user = this.getById(id);
        if(ObjectUtil.isNull(user)) {
            throw new TipException("用户不存在");
        }
        
        User newUser = new User();
        newUser.setId(id);
        newUser.setEnabled(YesOrNoEnum.YES.getValue().equals(user.getEnabled()) ? YesOrNoEnum.NO.getValue() : YesOrNoEnum.YES.getValue());
        
        this.updateById(newUser);
    }
    
    /**
     * 更新登录用户信息
     * @return
     */
    @Override
    public LoginUser getNewLoginUser() {
        LoginUser loginUser = LoginHelper.getLoginUser();
        if(loginUser == null) {
            throw new RuntimeException("用户没有登录");
        }
        
        Long userId = loginUser.getUserId();
        User user = this.getById(userId);
        LoginUser newLoginUser = this.getLoginUser(user);
        
        // 设置新的登录对象
        LoginHelper.setLoginUser(newLoginUser);
        
        return newLoginUser;
    }
    
    /**
     * 注册微信用户
     * @param phone 手机号码
     * @param openId
     * @return
     */
    @Override
    public UserVO registerWxUser(String phone, String openId) {
        if(StrUtil.isBlank(phone)) {
            throw new TipException("手机号码不可为空");
        }
        
        UserDTO dto = new UserDTO();
        dto.setIsEncrypt(false);
        dto.setPhone(phone);
        dto.setAccount(phone);
        dto.setOpenId(openId);
        dto.setPassword(UserConstant.DEFAULT_PASSWORD);
        
        String name = "用户";
        if (phone.length() >= 4) {
            // 拼上手机号码后四位
            name = name + phone.substring(phone.length() - 4);
        }
        dto.setName(name);
        
        // 默认生成头像
        try {
            File file = imageUtil.buildAvatarImage4Text(name.substring(0, 1));
            try {
                FileInfoVO fileInfoVO = fileInfoService.upload(file);
                dto.setAvatarFileId(fileInfoVO.getId());
            } finally {
                FileUtil.del(file);
            }
        } catch (Exception e) {
            log.error("生成头像失败", e);
        }
        
        UserVO userVo = this.add(dto);
        return userVo;
    }
    
    /**
     * 微信扫码注册用户
     * @param nickname 昵称
     * @param userUniqueKey 唯一key 作账号
     * @param openId 微信 openId
     * @return
     */
    @Override
    public UserVO registerWxScanUser(String nickname, String userUniqueKey, String openId) {
        if (StrUtil.isBlank(userUniqueKey)) {
            throw new TipException("用户唯一标识不可为空");
        }
        
        UserDTO dto = new UserDTO();
        dto.setIsEncrypt(false);
        dto.setAccount(userUniqueKey);
        dto.setOpenId(openId);
        dto.setPassword(UserConstant.DEFAULT_PASSWORD);
        dto.setName(nickname);
        
        // 默认生成头像
        try {
            File file = imageUtil.buildAvatarImage4Text(nickname.substring(0, 1));
            try {
                FileInfoVO fileInfoVO = fileInfoService.upload(file);
                dto.setAvatarFileId(fileInfoVO.getId());
            } finally {
                FileUtil.del(file);
            }
        } catch (Exception e) {
            log.error("生成头像失败", e);
        }
        
        UserVO userVo = this.add(dto);
        return userVo;
    }
}
