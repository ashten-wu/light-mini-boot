package com.ash.system.listener;

import com.ash.system.entity.User;
import com.ash.system.event.LoginSuccessEvent;
import com.ash.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 登录成功监听器
 * @author wuzw
 * @since 2025/2/7
 */
@Component
public class LoginSuccessListener {
    
    @Autowired
    private UserService userService;
    
    /**
     * 监听登录成功事件
     * @param event
     */
    @EventListener(LoginSuccessEvent.class)
    public void loginSuccess(LoginSuccessEvent event) {
        Object source = event.getSource();
        Long userId = (Long) source;
        
        // 更新最后登录日期
        User user = new User();
        user.setId(userId);
        user.setLastLoginTime(new Date());
        userService.updateById(user);
    }
}
