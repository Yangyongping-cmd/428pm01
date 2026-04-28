package com.canteen.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * CORS跨域过滤器
 * 处理前端Vue.js的跨域请求
 */
public class CORSFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(CORSFilter.class);
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("CORS跨域过滤器初始化完成");
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 获取请求来源
        String origin = httpRequest.getHeader("Origin");
        
        // 设置允许的来源
        if (origin != null && !origin.isEmpty()) {
            httpResponse.setHeader("Access-Control-Allow-Origin", origin);
        } else {
            // 允许所有来源（生产环境建议限制为具体域名）
            httpResponse.setHeader("Access-Control-Allow-Origin", "*");
        }
        
        // 设置允许的请求方法
        httpResponse.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        
        // 设置允许的请求头
        httpResponse.setHeader("Access-Control-Allow-Headers", 
                "Origin, X-Requested-With, Content-Type, Accept, Authorization, token");
        
        // 设置是否允许携带凭证
        httpResponse.setHeader("Access-Control-Allow-Credentials", "true");
        
        // 设置预检请求的有效期（秒）
        httpResponse.setHeader("Access-Control-Max-Age", "3600");
        
        // 设置暴露的响应头
        httpResponse.setHeader("Access-Control-Expose-Headers", "token, Authorization");
        
        // 处理OPTIONS预检请求
        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
            httpResponse.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        
        // 继续执行过滤器链
        chain.doFilter(request, response);
    }
    
    @Override
    public void destroy() {
        logger.info("CORS跨域过滤器销毁");
    }
}
