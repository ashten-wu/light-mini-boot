package com.ash.config;

import cn.dev33.satoken.config.SaTokenConfig;
import com.ash.common.core.config.properties.LightProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.util.AntPathMatcher;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.ApiKey;
import springfox.documentation.service.AuthorizationScope;
import springfox.documentation.service.SecurityReference;
import springfox.documentation.service.SecurityScheme;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spi.service.contexts.SecurityContext;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : whz
 * @date : 2023/5/17 10:01
 */
@EnableSwagger2
@Configuration
public class SwaggerConfig {

    @Autowired
    private LightProperties lightProperties;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    @Autowired
    private AntPathMatcher antPathMatcher;

    @Autowired
    private SaTokenConfig saTokenConfig;

    /**
     * 配置Swagger2相关的bean
     */
    @Bean
    public Docket docketDemo1() {
        return new Docket(DocumentationType.SWAGGER_2)
                .useDefaultResponseMessages(false)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.ash.system"))
                .paths(PathSelectors.any())
                .build()
                .securityContexts(securityContexts()) // 配置 Swagger 文档的安全上下文（定义哪些接口需要认证）
                .securitySchemes(securitySchemes()) // 定义 API 支持的安全认证方式
                .groupName("系统分组")
                ;
    }

    @Bean
    public Docket docketDemo2() {
        return new Docket(DocumentationType.SWAGGER_2)
                .useDefaultResponseMessages(false)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.ash.core"))
                .paths(PathSelectors.any())
                .build()
                .securityContexts(securityContexts())
                .securitySchemes(securitySchemes())
                .groupName("业务分组")
                ;
    }

    /**
     * 此处主要是API文档页面显示信息
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("光之巨人") // 标题
                .description("来自 M78 星云") // 描述
                .termsOfServiceUrl("") // 服务网址，一般写公司地址
                .version("0.1") // 版本
                .build();
    }
    
    /**
     * 安全模式，创建了一个安全认证方案列表（增加 Authorization 请求头）
     * 在 Swagger UI 界面的右上角会显示一个 Authorize 按钮，点击后可以输入 Token（Sa-Token 的 token）
     * @return
     */
    private List<SecurityScheme> securitySchemes() {
        List<SecurityScheme> result = new ArrayList<>();
        
        // 一般使用 sa-token 的请求头名称
        result.add(new ApiKey(HttpHeaders.AUTHORIZATION, saTokenConfig.getTokenName(), "header"));
        return result;
    }

    /**
     * 安全上下文，判断每个接口是否需要认证
     * 需要认证的接口在 Swagger UI 中会显示一个小锁图标
     */
    private List<SecurityContext> securityContexts() {
        // 设置需要登录的认证路径
        List<SecurityContext> securityContexts = new ArrayList<>();
        securityContexts.add(
                SecurityContext.builder()
                        .securityReferences(defaultAuth())
                        .operationSelector(o -> {
                            // 判断请求路径是否匹配ignore-path中的接口
                            String requestMappingPattern = o.requestMappingPattern();
                            for (String ignorePath : lightProperties.getWeb().getIgnorePath()) {
                                if (antPathMatcher.match(contextPath + ignorePath, requestMappingPattern)) {
                                    // 如果匹配，则创建一个没有任何安全要求的SecurityContext
                                    return false;
                                }
                            }
                            return true;
                        })
                        .build());
        return securityContexts;
    }

    /**
     * 默认的安全上引用
     */
    private List<SecurityReference> defaultAuth() {
        AuthorizationScope authorizationScope = new AuthorizationScope("global", "accessEverything");
        AuthorizationScope[] authorizationScopes = new AuthorizationScope[1];
        authorizationScopes[0] = authorizationScope;
        List<SecurityReference> securityReferences = new ArrayList<>();
        securityReferences.add(new SecurityReference(saTokenConfig.getTokenName(), authorizationScopes));
        return securityReferences;
    }

}
