package com.canteen.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

/**
 * 字符编码过滤器
 * 设置请求和响应的编码为UTF-8
 */
public class CharacterEncodingFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(CharacterEncodingFilter.class);
    
    // 默认编码
    private static final String DEFAULT_ENCODING = "UTF-8";
    
    // 编码配置
    private String encoding;
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 获取初始化参数中的编码设置
        encoding = filterConfig.getInitParameter("encoding");
        
        // 如果没有设置，使用默认编码
        if (encoding == null || encoding.trim().isEmpty()) {
            encoding = DEFAULT_ENCODING;
        }
        
        logger.info("字符编码过滤器初始化完成，编码: {}", encoding);
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        // 设置请求编码
        request.setCharacterEncoding(encoding);
        
        // 设置响应编码
        response.setCharacterEncoding(encoding);
        response.setContentType("text/html;charset=" + encoding);
        
        // 继续执行过滤器链
        chain.doFilter(request, response);
    }
    
    @Override
    public void destroy() {
        logger.info("字符编码过滤器销毁");
        encoding = null;
    }
}
