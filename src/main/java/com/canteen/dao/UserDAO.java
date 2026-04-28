package com.canteen.dao;

import com.canteen.entity.User;
import com.canteen.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问对象
 */
public class UserDAO extends BaseDAO<User> {
    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);
    
    public UserDAO() {
        super(User.class);
    }
    
    /**
     * 根据用户名查询用户
     */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM sys_user WHERE username = ?";
        return queryForObject(sql, username);
    }
    
    /**
     * 根据手机号查询用户
     */
    public User findByPhone(String phone) {
        String sql = "SELECT * FROM sys_user WHERE phone = ?";
        return queryForObject(sql, phone);
    }
    
    /**
     * 根据ID查询用户（带部门名称）
     */
    public User findByIdWithDept(Long userId) {
        String sql = "SELECT u.*, d.dept_name " +
                     "FROM sys_user u " +
                     "LEFT JOIN sys_dept d ON u.dept_id = d.dept_id " +
                     "WHERE u.user_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, userId);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = mapResultSetToUser(rs);
                user.setDeptName(rs.getString("dept_name"));
                return user;
            }
        } catch (SQLException e) {
            logger.error("根据ID查询用户失败", e);
            throw new RuntimeException("根据ID查询用户失败", e);
        } finally {
            DBUtil.closeAll(rs, pstmt, conn);
        }
        
        return null;
    }
    
    /**
     * 分页查询用户列表
     */
    public List<User> findByPage(int pageNum, int pageSize, String username, 
                                  Integer userType, Integer status, Long deptId) {
        StringBuilder sql = new StringBuilder(
            "SELECT u.*, d.dept_name " +
            "FROM sys_user u " +
            "LEFT JOIN sys_dept d ON u.dept_id = d.dept_id " +
            "WHERE 1=1 "
        );
        
        List<Object> params = new ArrayList<>();
        
        if (username != null && !username.trim().isEmpty()) {
            sql.append("AND (u.username LIKE ? OR u.real_name LIKE ?) ");
            params.add("%" + username + "%");
            params.add("%" + username + "%");
        }
        
        if (userType != null) {
            sql.append("AND u.user_type = ? ");
            params.add(userType);
        }
        
        if (status != null) {
            sql.append("AND u.status = ? ");
            params.add(status);
        }
        
        if (deptId != null && deptId > 0) {
            sql.append("AND u.dept_id = ? ");
            params.add(deptId);
        }
        
        sql.append("ORDER BY u.create_time DESC ");
        sql.append("LIMIT ?, ?");
        
        int offset = (pageNum - 1) * pageSize;
        params.add(offset);
        params.add(pageSize);
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<User> list = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql.toString());
            
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                User user = mapResultSetToUser(rs);
                user.setDeptName(rs.getString("dept_name"));
                list.add(user);
            }
        } catch (SQLException e) {
            logger.error("分页查询用户列表失败", e);
            throw new RuntimeException("分页查询用户列表失败", e);
        } finally {
            DBUtil.closeAll(rs, pstmt, conn);
        }
        
        return list;
    }
    
    /**
     * 查询用户总数
     */
    public long count(String username, Integer userType, Integer status, Long deptId) {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) FROM sys_user WHERE 1=1 "
        );
        
        List<Object> params = new ArrayList<>();
        
        if (username != null && !username.trim().isEmpty()) {
            sql.append("AND (username LIKE ? OR real_name LIKE ?) ");
            params.add("%" + username + "%");
            params.add("%" + username + "%");
        }
        
        if (userType != null) {
            sql.append("AND user_type = ? ");
            params.add(userType);
        }
        
        if (status != null) {
            sql.append("AND status = ? ");
            params.add(status);
        }
        
        if (deptId != null && deptId > 0) {
            sql.append("AND dept_id = ? ");
            params.add(deptId);
        }
        
        Object result = queryForValue(sql.toString(), params.toArray());
        return result != null ? ((Number) result).longValue() : 0L;
    }
    
    /**
     * 新增用户
     */
    public Long insert(User user) {
        String sql = "INSERT INTO sys_user (username, password, real_name, gender, " +
                     "phone, email, avatar, user_type, dept_id, status, remark) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        return executeInsert(sql,
            user.getUsername(),
            user.getPassword(),
            user.getRealName(),
            user.getGender(),
            user.getPhone(),
            user.getEmail(),
            user.getAvatar(),
            user.getUserType(),
            user.getDeptId(),
            user.getStatus(),
            user.getRemark()
        );
    }
    
    /**
     * 更新用户
     */
    public int update(User user) {
        String sql = "UPDATE sys_user SET real_name = ?, gender = ?, phone = ?, " +
                     "email = ?, avatar = ?, user_type = ?, dept_id = ?, " +
                     "status = ?, remark = ? WHERE user_id = ?";
        
        return executeUpdate(sql,
            user.getRealName(),
            user.getGender(),
            user.getPhone(),
            user.getEmail(),
            user.getAvatar(),
            user.getUserType(),
            user.getDeptId(),
            user.getStatus(),
            user.getRemark(),
            user.getUserId()
        );
    }
    
    /**
     * 更新用户密码
     */
    public int updatePassword(Long userId, String password) {
        String sql = "UPDATE sys_user SET password = ? WHERE user_id = ?";
        return executeUpdate(sql, password, userId);
    }
    
    /**
     * 更新用户状态
     */
    public int updateStatus(Long userId, Integer status) {
        String sql = "UPDATE sys_user SET status = ? WHERE user_id = ?";
        return executeUpdate(sql, status, userId);
    }
    
    /**
     * 更新最后登录时间
     */
    public int updateLastLoginTime(Long userId) {
        String sql = "UPDATE sys_user SET last_login_time = NOW() WHERE user_id = ?";
        return executeUpdate(sql, userId);
    }
    
    /**
     * 删除用户
     */
    public int delete(Long userId) {
        String sql = "DELETE FROM sys_user WHERE user_id = ?";
        return executeUpdate(sql, userId);
    }
    
    /**
     * 批量删除用户
     */
    public int batchDelete(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return 0;
        }
        
        StringBuilder sql = new StringBuilder("DELETE FROM sys_user WHERE user_id IN (");
        for (int i = 0; i < userIds.size(); i++) {
            if (i > 0) {
                sql.append(",");
            }
            sql.append("?");
        }
        sql.append(")");
        
        return executeUpdate(sql.toString(), userIds.toArray());
    }
    
    /**
     * 检查用户名是否存在
     */
    public boolean existsUsername(String username, Long excludeUserId) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM sys_user WHERE username = ? ");
        
        List<Object> params = new ArrayList<>();
        params.add(username);
        
        if (excludeUserId != null) {
            sql.append("AND user_id != ?");
            params.add(excludeUserId);
        }
        
        Object result = queryForValue(sql.toString(), params.toArray());
        return result != null && ((Number) result).longValue() > 0;
    }
    
    /**
     * 检查手机号是否存在
     */
    public boolean existsPhone(String phone, Long excludeUserId) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM sys_user WHERE phone = ? ");
        
        List<Object> params = new ArrayList<>();
        params.add(phone);
        
        if (excludeUserId != null) {
            sql.append("AND user_id != ?");
            params.add(excludeUserId);
        }
        
        Object result = queryForValue(sql.toString(), params.toArray());
        return result != null && ((Number) result).longValue() > 0;
    }
    
    /**
     * 将ResultSet映射为User对象
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getLong("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRealName(rs.getString("real_name"));
        user.setGender((Integer) rs.getObject("gender"));
        user.setPhone(rs.getString("phone"));
        user.setEmail(rs.getString("email"));
        user.setAvatar(rs.getString("avatar"));
        user.setUserType((Integer) rs.getObject("user_type"));
        user.setDeptId((Long) rs.getObject("dept_id"));
        user.setStatus((Integer) rs.getObject("status"));
        
        Timestamp createTime = rs.getTimestamp("create_time");
        if (createTime != null) {
            user.setCreateTime(new java.util.Date(createTime.getTime()));
        }
        
        Timestamp updateTime = rs.getTimestamp("update_time");
        if (updateTime != null) {
            user.setUpdateTime(new java.util.Date(updateTime.getTime()));
        }
        
        Timestamp lastLoginTime = rs.getTimestamp("last_login_time");
        if (lastLoginTime != null) {
            user.setLastLoginTime(new java.util.Date(lastLoginTime.getTime()));
        }
        
        user.setRemark(rs.getString("remark"));
        
        return user;
    }
}
