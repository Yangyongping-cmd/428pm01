package com.canteen.listener;

import com.canteen.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * 应用程序上下文监听器
 * 用于在应用启动时初始化资源，关闭时释放资源
 */
public class ApplicationContextListener implements ServletContextListener {
    private static final Logger logger = LoggerFactory.getLogger(ApplicationContextListener.class);
    
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("========================================");
        logger.info("食堂管理系统正在启动...");
        logger.info("========================================");
        
        // 获取ServletContext
        ServletContext servletContext = sce.getServletContext();
        
        // 获取并设置系统配置
        String systemName = servletContext.getInitParameter("systemName");
        String systemVersion = servletContext.getInitParameter("systemVersion");
        
        if (systemName == null) {
            systemName = "食堂管理系统";
        }
        if (systemVersion == null) {
            systemVersion = "1.0.0";
        }
        
        // 将系统信息存入ServletContext
        servletContext.setAttribute("systemName", systemName);
        servletContext.setAttribute("systemVersion", systemVersion);
        servletContext.setAttribute("systemStartTime", System.currentTimeMillis());
        
        // 初始化数据库连接池
        try {
            // 触发DBUtil的静态初始化块
            DBUtil.getConnection();
            logger.info("数据库连接池初始化成功");
        } catch (Exception e) {
            logger.error("数据库连接池初始化失败", e);
        }
        
        logger.info("系统名称: {}", systemName);
        logger.info("系统版本: {}", systemVersion);
        logger.info("应用程序上下文初始化完成");
    }
    
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("========================================");
        logger.info("食堂管理系统正在关闭...");
        logger.info("========================================");
        
        // 关闭数据库连接池
        try {
            if (DBUtil.getDataSource() != null) {
                DBUtil.getDataSource().close();
                logger.info("数据库连接池已关闭");
            }
        } catch (Exception e) {
            logger.error("关闭数据库连接池失败", e);
        }
        
        logger.info("应用程序上下文已销毁");
    }
}
