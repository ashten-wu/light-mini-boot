package com.ash.common.satoken.config;

import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.SaTokenDaoRedisJackson;
import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.router.SaHttpMethod;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.json.JSONUtil;
import com.ash.common.core.config.properties.LightProperties;
import com.ash.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;

/**
 * SaToken 自定义配置
 * @author wuzw
 * @since 2025/2/7
 */
@Configuration
@Slf4j
public class SaTokenCoustomConfig {
    
    @Autowired
    private SaTokenConfig saTokenConfig;
    
    @Autowired
    private LightProperties lightProperties;
    
    /**
     * 注册全局过滤器
     * @return
     */
    @Bean
    public SaServletFilter saServletFilter() {
        SaServletFilter filter = new SaServletFilter();
        filter.addInclude("/**")
                .setExcludeList(lightProperties.getWeb().getIgnorePath())
                .setAuth(obj -> {
                    log.trace("进入Sa-Token全局认证");
                    
                    // 增加规则
                    // 登录认证，拦截所有路由
                    SaRouter.match("/**")
                            .notMatch(lightProperties.getWeb().getIgnorePath())
                            .check(r -> StpUtil.checkLogin()) // 检查登录状态
                    ;
                    
                    log.trace("token校验成功");
                    
                    // 有操作时续签token,避免token突然失效
                    StpUtil.renewTimeout(saTokenConfig.getTimeout());
                    
                })
                .setError(e -> {
                    log.error("Sa-Token异常处理", e);
                    
                    // 设置响应头
                    SaHolder.getResponse().setHeader("Content-Type", "application/json;charset=UTF-8");
                    
                    // 使用封装的 JSON 工具类转换数据格式
                    return JSONUtil.toJsonStr(R.error(R.UNAUTHORIZED, e.getMessage()));
                })
                .setBeforeAuth(r -> {
                    // 设置一些安全响应头
                    SaHolder.getResponse()
                            // 服务器名称
                            .setServer("reservoir-monitor")
                            // 是否可以在iframe显示视图： DENY=不可以 | SAMEORIGIN=同域下可以 | ALLOW-FROM uri=指定域名下可以
                            .setHeader("X-Frame-Options", "SAMEORIGIN")
                            // 是否启用浏览器默认XSS防护： 0=禁用 | 1=启用 | 1; mode=block 启用, 并在检查到XSS攻击时，停止渲染页面
                            .setHeader("X-XSS-Protection", "1; mode=block")
                            // 禁用浏览器内容嗅探
                            .setHeader("X-Content-Type-Options", "nosniff")
                            
                            // ---------- 设置跨域响应头 ----------
                            // 允许指定域访问跨域资源
                            .setHeader("Access-Control-Allow-Origin", "*")
                            // 允许所有请求方式
                            .setHeader("Access-Control-Allow-Methods", "*")
                            // 允许的header参数
                            .setHeader("Access-Control-Allow-Headers", "*")
                            // 有效时间
                            .setHeader("Access-Control-Max-Age", "3600")
                    ;
                    
                    // 如果是预检请求，则立即返回到前端
                    SaRouter.match(SaHttpMethod.OPTIONS).back();
                });
        
        return filter;
    }
    
    /**
     * 注入一个集成 Redis 的 SaToken Dao
     * @param redisConnectionFactory
     * @return
     */
    @Bean
    public SaTokenDao saTokenDao(RedisConnectionFactory redisConnectionFactory) {
        SaTokenDaoRedisJackson saTokenDao = new SaTokenDaoRedisJackson();
        saTokenDao.init(redisConnectionFactory);
        return saTokenDao;
    }
}
