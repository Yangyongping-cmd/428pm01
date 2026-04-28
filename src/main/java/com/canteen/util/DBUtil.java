package com.canteen.util;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.pool.DruidDataSourceFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库连接工具类
 * 使用Druid连接池管理数据库连接
 */
public class DBUtil {
    private static final Logger logger = LoggerFactory.getLogger(DBUtil.class);
    
    // Druid数据源
    private static DruidDataSource dataSource = null;
    
    // 线程局部变量，用于存储当前线程的数据库连接
    private static ThreadLocal<Connection> threadLocal = new ThreadLocal<>();
    
    static {
        initDataSource();
    }
    
    /**
     * 初始化数据库连接池
     */
    private static void initDataSource() {
        try {
            // 加载配置文件
            Properties props = new Properties();
            InputStream is = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
            
            if (is == null) {
                logger.error("无法找到数据库配置文件 db.properties");
                throw new RuntimeException("无法找到数据库配置文件 db.properties");
            }
            
            props.load(is);
            is.close();
            
            // 创建Druid数据源
            dataSource = (DruidDataSource) DruidDataSourceFactory.createDataSource(props);
            
            logger.info("数据库连接池初始化成功");
        } catch (Exception e) {
            logger.error("数据库连接池初始化失败", e);
            throw new RuntimeException("数据库连接池初始化失败", e);
        }
    }
    
    /**
     * 获取数据库连接
     * @return Connection对象
     * @throws SQLException
     */
    public static Connection getConnection() throws SQLException {
        // 先从ThreadLocal中获取
        Connection conn = threadLocal.get();
        
        if (conn == null || conn.isClosed()) {
            // 从连接池获取新连接
            conn = dataSource.getConnection();
            // 将连接存入ThreadLocal
            threadLocal.set(conn);
        }
        
        return conn;
    }
    
    /**
     * 关闭数据库连接
     * @param conn Connection对象
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                // 从ThreadLocal中移除
                threadLocal.remove();
            } catch (SQLException e) {
                logger.error("关闭数据库连接失败", e);
            }
        }
    }
    
    /**
     * 关闭PreparedStatement
     * @param pstmt PreparedStatement对象
     */
    public static void closePreparedStatement(PreparedStatement pstmt) {
        if (pstmt != null) {
            try {
                pstmt.close();
            } catch (SQLException e) {
                logger.error("关闭PreparedStatement失败", e);
            }
        }
    }
    
    /**
     * 关闭ResultSet
     * @param rs ResultSet对象
     */
    public static void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                logger.error("关闭ResultSet失败", e);
            }
        }
    }
    
    /**
     * 关闭所有资源
     * @param rs ResultSet对象
     * @param pstmt PreparedStatement对象
     * @param conn Connection对象
     */
    public static void closeAll(ResultSet rs, PreparedStatement pstmt, Connection conn) {
        closeResultSet(rs);
        closePreparedStatement(pstmt);
        closeConnection(conn);
    }
    
    /**
     * 开启事务
     * @throws SQLException
     */
    public static void beginTransaction() throws SQLException {
        Connection conn = getConnection();
        if (conn != null) {
            conn.setAutoCommit(false);
        }
    }
    
    /**
     * 提交事务
     * @throws SQLException
     */
    public static void commitTransaction() throws SQLException {
        Connection conn = getConnection();
        if (conn != null) {
            conn.commit();
            conn.setAutoCommit(true);
        }
    }
    
    /**
     * 回滚事务
     * @throws SQLException
     */
    public static void rollbackTransaction() throws SQLException {
        Connection conn = getConnection();
        if (conn != null) {
            conn.rollback();
            conn.setAutoCommit(true);
        }
    }
    
    /**
     * 获取数据源
     * @return DruidDataSource对象
     */
    public static DruidDataSource getDataSource() {
        return dataSource;
    }
}
