package com.ash.system.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author Create by whz at 2024/2/20
 */
public class LoginSuccessEvent extends ApplicationEvent {
    
    private static final long serialVersionUID = -5446960676754591390L;
    
    public LoginSuccessEvent(Long userId) {
        super(userId);
    }

}
