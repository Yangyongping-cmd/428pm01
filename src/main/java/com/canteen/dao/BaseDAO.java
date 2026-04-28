package com.canteen.dao;

import com.canteen.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 基础DAO类，提供通用的CRUD操作
 * @param <T> 实体类型
 */
public abstract class BaseDAO<T> {
    private static final Logger logger = LoggerFactory.getLogger(BaseDAO.class);
    
    protected final Class<T> entityClass;
    
    public BaseDAO(Class<T> entityClass) {
        this.entityClass = entityClass;
    }
    
    /**
     * 执行更新操作（INSERT, UPDATE, DELETE）
     * @param sql SQL语句
     * @param params 参数数组
     * @return 受影响的行数
     */
    protected int executeUpdate(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        int result = 0;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            // 设置参数
            setParams(pstmt, params);
            
            // 执行更新
            result = pstmt.executeUpdate();
            
            logger.debug("执行SQL: {}, 受影响行数: {}", sql, result);
        } catch (SQLException e) {
            logger.error("执行SQL失败: " + sql, e);
            throw new RuntimeException("执行SQL失败: " + sql, e);
        } finally {
            DBUtil.closeAll(null, pstmt, conn);
        }
        
        return result;
    }
    
    /**
     * 执行插入操作并返回生成的主键
     * @param sql SQL语句
     * @param params 参数数组
     * @return 生成的主键值
     */
    protected Long executeInsert(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Long generatedKey = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            // 设置参数
            setParams(pstmt, params);
            
            // 执行插入
            pstmt.executeUpdate();
            
            // 获取生成的主键
            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                generatedKey = rs.getLong(1);
            }
            
            logger.debug("执行插入SQL: {}, 生成主键: {}", sql, generatedKey);
        } catch (SQLException e) {
            logger.error("执行插入SQL失败: " + sql, e);
            throw new RuntimeException("执行插入SQL失败: " + sql, e);
        } finally {
            DBUtil.closeAll(rs, pstmt, conn);
        }
        
        return generatedKey;
    }
    
    /**
     * 执行查询操作，返回单个对象
     * @param sql SQL语句
     * @param params 参数数组
     * @return 查询结果对象
     */
    protected T queryForObject(String sql, Object... params) {
        List<T> list = queryForList(sql, params);
        return list.isEmpty() ? null : list.get(0);
    }
    
    /**
     * 执行查询操作，返回对象列表
     * @param sql SQL语句
     * @param params 参数数组
     * @return 查询结果列表
     */
    protected List<T> queryForList(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<T> list = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            // 设置参数
            setParams(pstmt, params);
            
            // 执行查询
            rs = pstmt.executeQuery();
            
            // 处理结果集
            while (rs.next()) {
                T entity = mapResultSetToEntity(rs);
                list.add(entity);
            }
            
            logger.debug("执行查询SQL: {}, 返回行数: {}", sql, list.size());
        } catch (SQLException e) {
            logger.error("执行查询SQL失败: " + sql, e);
            throw new RuntimeException("执行查询SQL失败: " + sql, e);
        } finally {
            DBUtil.closeAll(rs, pstmt, conn);
        }
        
        return list;
    }
    
    /**
     * 执行查询操作，返回单个值（如COUNT, SUM等）
     * @param sql SQL语句
     * @param params 参数数组
     * @return 查询结果值
     */
    protected Object queryForValue(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Object result = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            // 设置参数
            setParams(pstmt, params);
            
            // 执行查询
            rs = pstmt.executeQuery();
            
            // 处理结果集
            if (rs.next()) {
                result = rs.getObject(1);
            }
            
            logger.debug("执行查询SQL: {}, 返回值: {}", sql, result);
        } catch (SQLException e) {
            logger.error("执行查询SQL失败: " + sql, e);
            throw new RuntimeException("执行查询SQL失败: " + sql, e);
        } finally {
            DBUtil.closeAll(rs, pstmt, conn);
        }
        
        return result;
    }
    
    /**
     * 设置PreparedStatement的参数
     */
    private void setParams(PreparedStatement pstmt, Object... params) throws SQLException {
        if (params != null && params.length > 0) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
        }
    }
    
    /**
     * 将ResultSet映射为实体对象
     * 使用反射自动映射字段
     */
    private T mapResultSetToEntity(ResultSet rs) throws SQLException {
        try {
            T entity = entityClass.newInstance();
            Field[] fields = entityClass.getDeclaredFields();
            
            for (Field field : fields) {
                // 跳过静态字段和final字段
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) ||
                    java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                    continue;
                }
                
                field.setAccessible(true);
                String fieldName = field.getName();
                String columnName = camelToUnderline(fieldName);
                
                try {
                    Object value = rs.getObject(columnName);
                    
                    // 处理特殊类型
                    if (value != null) {
                        if (field.getType() == Long.class && value instanceof Integer) {
                            value = ((Integer) value).longValue();
                        } else if (field.getType() == Integer.class && value instanceof Long) {
                            value = ((Long) value).intValue();
                        } else if (field.getType() == java.util.Date.class && value instanceof java.sql.Timestamp) {
                            value = new java.util.Date(((java.sql.Timestamp) value).getTime());
                        } else if (field.getType() == java.util.Date.class && value instanceof java.sql.Date) {
                            value = new java.util.Date(((java.sql.Date) value).getTime());
                        }
                    }
                    
                    field.set(entity, value);
                } catch (SQLException e) {
                    // 如果字段不存在于结果集中，忽略
                    continue;
                }
            }
            
            return entity;
        } catch (InstantiationException | IllegalAccessException e) {
            logger.error("映射ResultSet到实体失败", e);
            throw new SQLException("映射ResultSet到实体失败", e);
        }
    }
    
    /**
     * 驼峰命名转换为下划线命名
     */
    private String camelToUnderline(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        
        StringBuilder sb = new StringBuilder();
        for (char c : str.toCharArray()) {
            if (Character.isUpperCase(c)) {
                sb.append("_").append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        
        return sb.toString();
    }
    
    /**
     * 下划线命名转换为驼峰命名
     */
    private String underlineToCamel(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        
        StringBuilder sb = new StringBuilder();
        boolean toUpperCase = false;
        
        for (char c : str.toCharArray()) {
            if (c == '_') {
                toUpperCase = true;
            } else {
                if (toUpperCase) {
                    sb.append(Character.toUpperCase(c));
                    toUpperCase = false;
                } else {
                    sb.append(c);
                }
            }
        }
        
        return sb.toString();
    }
}
