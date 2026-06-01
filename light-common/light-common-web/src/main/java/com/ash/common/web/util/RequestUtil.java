package com.ash.common.web.util;

import com.ash.common.core.constants.RequestConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

/**
 * @author Create by whz at 2023/12/14
 */
@Slf4j
public class RequestUtil {

    /**
     * nginx转发用这个，nginx要配置 proxy_set_header X-Forwarded-Proto $scheme;
     * 也可以配置nginx强制https
     */
    public static String getDomainNginx(HttpServletRequest request)
    {
        StringBuffer url = request.getRequestURL();

        // 获取 X-Forwarded-Proto 头部的值
        String forwardedProto = request.getHeader("X-Forwarded-Proto");

        // 使用 X-Forwarded-Proto 的值来确定协议
        String protocol = "http"; // 默认为 http
        if ("https".equalsIgnoreCase(forwardedProto)) {
            protocol = "https";
        }

        // 构建最终的 URL
        return protocol + url.substring(url.indexOf("://"), url.indexOf(request.getServletPath()));
    }
    
    /**
     * 获取域名前缀
     * @return
     */
    public static String getViewPrefix() {
        try {
            RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
            if (Objects.isNull(requestAttributes)) {
                return "";
            }
            HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
            return getDomainNginx(request) + RequestConstants.VIEW_FILE_PATH;
        } catch (Exception e) {
            log.error("获取网络访问地址失败：" + e.getMessage());
            return "";
        }
    }

}
