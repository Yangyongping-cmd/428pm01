package com.canteen.filter;

import com.canteen.util.JsonUtil;
import com.canteen.util.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 登录过滤器
 * 检查用户是否登录，未登录则返回401
 */
public class LoginFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(LoginFilter.class);
    
    // 排除的路径集合
    private Set<String> excludePaths = new HashSet<>();
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 获取初始化参数中的排除路径
        String excludePathsStr = filterConfig.getInitParameter("excludePaths");
        
        if (excludePathsStr != null && !excludePathsStr.trim().isEmpty()) {
            String[] paths = excludePathsStr.split(",");
            for (String path : paths) {
                excludePaths.add(path.trim());
            }
        }
        
        // 确保默认排除路径已添加
        excludePaths.add("/api/login");
        excludePaths.add("/api/register");
        excludePaths.add("/api/captcha");
        
        logger.info("登录过滤器初始化完成，排除路径: {}", excludePaths);
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 获取请求路径
        String requestPath = httpRequest.getServletPath();
        String pathInfo = httpRequest.getPathInfo();
        if (pathInfo != null) {
            requestPath += pathInfo;
        }
        
        // 检查是否是排除路径
        if (isExcludedPath(requestPath)) {
            logger.debug("路径{}属于排除路径，不进行登录检查", requestPath);
            chain.doFilter(request, response);
            return;
        }
        
        // 检查用户是否登录
        HttpSession session = httpRequest.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            // 检查请求头中的token（支持Token方式登录）
            String token = httpRequest.getHeader("token");
            if (token == null || token.trim().isEmpty()) {
                token = httpRequest.getParameter("token");
            }
            
            // TODO: 这里可以实现Token验证逻辑
            // 暂时只支持Session方式，Token方式后续扩展
            
            // 用户未登录，返回401
            logger.warn("用户未登录，请求路径: {}", requestPath);
            
            // 设置响应类型为JSON
            httpResponse.setContentType("application/json;charset=UTF-8");
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            
            // 返回统一响应格式
            Result<Object> result = Result.unauthorized("请先登录");
            httpResponse.getWriter().write(JsonUtil.toJson(result));
            return;
        }
        
        // 用户已登录，继续执行
        logger.debug("用户已登录，请求路径: {}", requestPath);
        chain.doFilter(request, response);
    }
    
    /**
     * 检查是否是排除路径
     */
    private boolean isExcludedPath(String requestPath) {
        // 精确匹配
        if (excludePaths.contains(requestPath)) {
            return true;
        }
        
        // 模糊匹配（支持*通配符）
        for (String excludePath : excludePaths) {
            if (excludePath.contains("*")) {
                // 简单的通配符匹配
                String regex = excludePath.replace("*", ".*");
                if (requestPath.matches(regex)) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    @Override
    public void destroy() {
        logger.info("登录过滤器销毁");
        excludePaths.clear();
    }
}
