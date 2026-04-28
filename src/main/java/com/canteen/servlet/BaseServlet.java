package com.canteen.servlet;

import com.canteen.util.JsonUtil;
import com.canteen.util.Result;
import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * 基础Servlet类
 * 所有业务Servlet都继承此类，统一处理请求分发
 */
public abstract class BaseServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(BaseServlet.class);
    
    /**
     * 重写service方法，根据method参数分发到对应的方法
     */
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // 设置响应编码
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        // 获取要调用的方法名
        String methodName = request.getParameter("method");
        
        // 如果URL中没有method参数，尝试从请求体中解析
        if (methodName == null || methodName.trim().isEmpty()) {
            // 检查是否是POST请求，且有JSON数据
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                String contentType = request.getContentType();
                if (contentType != null && contentType.contains("application/json")) {
                    try {
                        // 读取请求体
                        String jsonBody = readJsonBody(request);
                        if (jsonBody != null && !jsonBody.isEmpty()) {
                            // 解析JSON，查找method字段
                            Map<String, Object> map = JsonUtil.parseObject(jsonBody);
                            if (map != null && map.containsKey("method")) {
                                methodName = (String) map.get("method");
                            }
                        }
                    } catch (Exception e) {
                        logger.error("解析请求体失败", e);
                    }
                }
            }
        }
        
        // 如果还是没有methodName，默认执行list方法
        if (methodName == null || methodName.trim().isEmpty()) {
            methodName = "list";
        }
        
        try {
            // 获取当前类的方法
            Method method = this.getClass().getMethod(methodName, 
                    HttpServletRequest.class, HttpServletResponse.class);
            
            // 调用方法
            method.invoke(this, request, response);
            
        } catch (NoSuchMethodException e) {
            logger.error("方法不存在: {}", methodName, e);
            writeJson(response, Result.fail("方法不存在: " + methodName));
        } catch (IllegalAccessException | InvocationTargetException e) {
            logger.error("调用方法失败: {}", methodName, e);
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                writeJson(response, Result.fail(cause.getMessage()));
            } else {
                writeJson(response, Result.fail("系统错误: " + e.getMessage()));
            }
        }
    }
    
    /**
     * 将Java对象转换为JSON并写入响应
     */
    protected void writeJson(HttpServletResponse response, Object obj) {
        try {
            String json = JsonUtil.toJson(obj);
            response.getWriter().write(json);
            response.getWriter().flush();
        } catch (IOException e) {
            logger.error("写入响应失败", e);
        }
    }
    
    /**
     * 读取JSON请求体
     */
    protected String readJsonBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }
    
    /**
     * 从请求参数中封装对象
     */
    protected <T> T getRequestObject(HttpServletRequest request, Class<T> clazz) {
        try {
            T obj = clazz.newInstance();
            
            // 尝试从JSON请求体解析
            String contentType = request.getContentType();
            if (contentType != null && contentType.contains("application/json")) {
                String jsonBody = readJsonBody(request);
                if (jsonBody != null && !jsonBody.isEmpty()) {
                    return JsonUtil.fromJson(jsonBody, clazz);
                }
            }
            
            // 从请求参数解析
            Map<String, Object> params = new HashMap<>();
            Enumeration<String> paramNames = request.getParameterNames();
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                String[] paramValues = request.getParameterValues(paramName);
                if (paramValues.length == 1) {
                    params.put(paramName, paramValues[0]);
                } else {
                    params.put(paramName, paramValues);
                }
            }
            
            // 使用BeanUtils填充对象
            BeanUtils.populate(obj, params);
            
            return obj;
        } catch (InstantiationException | IllegalAccessException | 
                 InvocationTargetException | IOException e) {
            logger.error("封装请求对象失败", e);
            throw new RuntimeException("封装请求对象失败", e);
        }
    }
    
    /**
     * 获取int类型的请求参数
     */
    protected int getIntParam(HttpServletRequest request, String paramName, int defaultValue) {
        String value = request.getParameter(paramName);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * 获取long类型的请求参数
     */
    protected long getLongParam(HttpServletRequest request, String paramName, long defaultValue) {
        String value = request.getParameter(paramName);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * 获取字符串类型的请求参数
     */
    protected String getStringParam(HttpServletRequest request, String paramName, String defaultValue) {
        String value = request.getParameter(paramName);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }
    
    /**
     * 获取Integer类型的请求参数（可能为null）
     */
    protected Integer getIntegerParam(HttpServletRequest request, String paramName) {
        String value = request.getParameter(paramName);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * 获取Long类型的请求参数（可能为null）
     */
    protected Long getLongParamNullable(HttpServletRequest request, String paramName) {
        String value = request.getParameter(paramName);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
