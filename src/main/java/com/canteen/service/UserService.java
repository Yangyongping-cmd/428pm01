package com.canteen.service;

import com.canteen.dao.UserDAO;
import com.canteen.entity.User;
import com.canteen.util.DBUtil;
import com.canteen.util.InputValidator;
import com.canteen.util.InputValidator.ValidationResult;
import com.canteen.util.PageResult;
import com.canteen.util.PasswordValidator;
import com.canteen.util.PasswordValidator.PasswordValidationResult;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 用户服务类
 */
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    private UserDAO userDAO = new UserDAO();
    
    /**
     * 用户登录
     */
    public User login(String username, String password) {
        logger.info("用户登录: username={}", username);
        
        // 根据用户名查询用户
        User user = userDAO.findByUsername(username);
        
        if (user == null) {
            logger.warn("用户不存在: username={}", username);
            return null;
        }
        
        // 检查用户状态
        if (user.getStatus() == null || user.getStatus() == 0) {
            logger.warn("用户已被禁用: username={}", username);
            return null;
        }
        
        // 验证密码（使用BCrypt）
        if (BCrypt.checkpw(password, user.getPassword())) {
            // 更新最后登录时间
            userDAO.updateLastLoginTime(user.getUserId());
            
            // 清除密码，避免返回给前端
            user.setPassword(null);
            
            logger.info("用户登录成功: username={}, userId={}", username, user.getUserId());
            return user;
        } else {
            logger.warn("密码错误: username={}", username);
            return null;
        }
    }
    
    /**
     * 用户注册
     */
    public User register(User user) {
        logger.info("用户注册: username={}", user.getUsername());
        
        // ============ 输入验证 ============
        StringBuilder validationErrors = new StringBuilder();
        
        // 验证用户名
        ValidationResult usernameResult = InputValidator.validateUsername(user.getUsername());
        if (!usernameResult.isValid()) {
            validationErrors.append(String.join("; ", usernameResult.getErrors()));
        } else {
            // 使用清理后的用户名
            user.setUsername(usernameResult.getCleanedValue());
        }
        
        // 验证真实姓名
        ValidationResult realNameResult = InputValidator.validateRealName(user.getRealName());
        if (!realNameResult.isValid()) {
            if (validationErrors.length() > 0) validationErrors.append("; ");
            validationErrors.append(String.join("; ", realNameResult.getErrors()));
        } else {
            user.setRealName(realNameResult.getCleanedValue());
        }
        
        // 验证手机号
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            ValidationResult phoneResult = InputValidator.validatePhone(user.getPhone());
            if (!phoneResult.isValid()) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append(String.join("; ", phoneResult.getErrors()));
            } else if (phoneResult.getCleanedValue() != null) {
                user.setPhone(phoneResult.getCleanedValue());
            }
        }
        
        // 验证邮箱
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            ValidationResult emailResult = InputValidator.validateEmail(user.getEmail());
            if (!emailResult.isValid()) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append(String.join("; ", emailResult.getErrors()));
            } else if (emailResult.getCleanedValue() != null) {
                user.setEmail(emailResult.getCleanedValue());
            }
        }
        
        // 验证备注
        if (user.getRemark() != null && !user.getRemark().trim().isEmpty()) {
            ValidationResult remarkResult = InputValidator.validateRemark(user.getRemark());
            if (!remarkResult.isValid()) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append(String.join("; ", remarkResult.getErrors()));
            } else if (remarkResult.getCleanedValue() != null) {
                user.setRemark(remarkResult.getCleanedValue());
            }
        }
        
        // 验证用户类型
        if (user.getUserType() != null) {
            if (user.getUserType() < 1 || user.getUserType() > 3) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append("用户类型无效");
            }
        }
        
        // 验证状态
        if (user.getStatus() != null) {
            if (user.getStatus() < 0 || user.getStatus() > 1) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append("状态值无效");
            }
        }
        
        // 如果有验证错误，抛出异常
        if (validationErrors.length() > 0) {
            logger.warn("输入验证失败: username={}, errors={}", user.getUsername(), validationErrors);
            throw new RuntimeException("输入验证失败: " + validationErrors.toString());
        }
        
        // ============ 业务逻辑 ============
        // 检查用户名是否已存在
        if (userDAO.existsUsername(user.getUsername(), null)) {
            logger.warn("用户名已存在: username={}", user.getUsername());
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查手机号是否已存在
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            if (userDAO.existsPhone(user.getPhone(), null)) {
                logger.warn("手机号已存在: phone={}", user.getPhone());
                throw new RuntimeException("手机号已存在");
            }
        }
        
        // 密码强度校验
        PasswordValidationResult validation = PasswordValidator.validate(user.getPassword(), user.getUsername());
        if (!validation.isValid()) {
            logger.warn("密码强度校验失败: username={}, errors={}", user.getUsername(), validation.getErrors());
            throw new RuntimeException("密码不符合要求: " + validation.getMessage());
        }
        
        // 记录密码强度信息（警告级别，如果强度不够）
        if (validation.getStrength().getLevel() <= 1) {
            logger.warn("用户密码强度较低: username={}, strength={}, score={}", 
                user.getUsername(), validation.getStrength().getDescription(), validation.getScore());
        }
        
        // 加密密码
        String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());
        user.setPassword(hashedPassword);
        
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getUserType() == null) {
            user.setUserType(3); // 默认是就餐人员
        }
        
        // 插入用户
        Long userId = userDAO.insert(user);
        
        if (userId == null || userId <= 0) {
            logger.error("用户注册失败: username={}", user.getUsername());
            throw new RuntimeException("用户注册失败");
        }
        
        // 查询并返回用户信息
        User savedUser = userDAO.findByIdWithDept(userId);
        savedUser.setPassword(null);
        
        logger.info("用户注册成功: username={}, userId={}", user.getUsername(), userId);
        return savedUser;
    }
    
    /**
     * 根据ID查询用户
     */
    public User getUserById(Long userId) {
        User user = userDAO.findByIdWithDept(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
    
    /**
     * 分页查询用户列表
     */
    public PageResult<User> getUserPage(int pageNum, int pageSize, String username, 
                                         Integer userType, Integer status, Long deptId) {
        // 查询用户列表
        List<User> list = userDAO.findByPage(pageNum, pageSize, username, userType, status, deptId);
        
        // 清除密码
        for (User user : list) {
            user.setPassword(null);
        }
        
        // 查询总数
        long total = userDAO.count(username, userType, status, deptId);
        
        // 构建分页结果
        return new PageResult<>(list, pageNum, pageSize, total);
    }
    
    /**
     * 新增用户
     */
    public User addUser(User user) {
        logger.info("新增用户: username={}", user.getUsername());
        
        // ============ 输入验证 ============
        StringBuilder validationErrors = new StringBuilder();
        
        // 验证用户名
        ValidationResult usernameResult = InputValidator.validateUsername(user.getUsername());
        if (!usernameResult.isValid()) {
            validationErrors.append(String.join("; ", usernameResult.getErrors()));
        } else {
            user.setUsername(usernameResult.getCleanedValue());
        }
        
        // 验证真实姓名
        ValidationResult realNameResult = InputValidator.validateRealName(user.getRealName());
        if (!realNameResult.isValid()) {
            if (validationErrors.length() > 0) validationErrors.append("; ");
            validationErrors.append(String.join("; ", realNameResult.getErrors()));
        } else {
            user.setRealName(realNameResult.getCleanedValue());
        }
        
        // 验证手机号
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            ValidationResult phoneResult = InputValidator.validatePhone(user.getPhone());
            if (!phoneResult.isValid()) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append(String.join("; ", phoneResult.getErrors()));
            } else if (phoneResult.getCleanedValue() != null) {
                user.setPhone(phoneResult.getCleanedValue());
            }
        }
        
        // 验证邮箱
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            ValidationResult emailResult = InputValidator.validateEmail(user.getEmail());
            if (!emailResult.isValid()) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append(String.join("; ", emailResult.getErrors()));
            } else if (emailResult.getCleanedValue() != null) {
                user.setEmail(emailResult.getCleanedValue());
            }
        }
        
        // 验证备注
        if (user.getRemark() != null && !user.getRemark().trim().isEmpty()) {
            ValidationResult remarkResult = InputValidator.validateRemark(user.getRemark());
            if (!remarkResult.isValid()) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append(String.join("; ", remarkResult.getErrors()));
            } else if (remarkResult.getCleanedValue() != null) {
                user.setRemark(remarkResult.getCleanedValue());
            }
        }
        
        // 验证用户类型
        if (user.getUserType() != null) {
            if (user.getUserType() < 1 || user.getUserType() > 3) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append("用户类型无效");
            }
        }
        
        // 验证部门ID
        if (user.getDeptId() != null) {
            if (user.getDeptId() <= 0) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append("部门ID无效");
            }
        }
        
        // 验证状态
        if (user.getStatus() != null) {
            if (user.getStatus() < 0 || user.getStatus() > 1) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append("状态值无效");
            }
        }
        
        // 如果有验证错误，抛出异常
        if (validationErrors.length() > 0) {
            logger.warn("输入验证失败: username={}, errors={}", user.getUsername(), validationErrors);
            throw new RuntimeException("输入验证失败: " + validationErrors.toString());
        }
        
        // ============ 业务逻辑 ============
        // 检查用户名是否已存在
        if (userDAO.existsUsername(user.getUsername(), null)) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查手机号是否已存在
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            if (userDAO.existsPhone(user.getPhone(), null)) {
                throw new RuntimeException("手机号已存在");
            }
        }
        
        // 密码强度校验
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            // 管理员提供了密码，进行强度校验
            PasswordValidationResult validation = PasswordValidator.validate(user.getPassword(), user.getUsername());
            if (!validation.isValid()) {
                logger.warn("密码强度校验失败: username={}, errors={}", user.getUsername(), validation.getErrors());
                throw new RuntimeException("密码不符合要求: " + validation.getMessage());
            }
            
            if (validation.getStrength().getLevel() <= 1) {
                logger.warn("用户密码强度较低: username={}, strength={}, score={}", 
                    user.getUsername(), validation.getStrength().getDescription(), validation.getScore());
            }
            
            // 加密密码
            user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));
        } else {
            // 管理员没有提供密码，使用默认密码
            // 记录警告，建议用户首次登录时修改
            logger.warn("管理员创建用户时未提供密码，使用默认密码: username={}", user.getUsername());
            
            // 默认密码 123456 - 仅用于首次登录，用户应尽快修改
            user.setPassword(BCrypt.hashpw("123456", BCrypt.gensalt()));
        }
        
        // 设置默认状态
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        
        // 插入用户
        Long userId = userDAO.insert(user);
        
        if (userId == null || userId <= 0) {
            throw new RuntimeException("新增用户失败");
        }
        
        // 查询并返回用户信息
        User savedUser = userDAO.findByIdWithDept(userId);
        savedUser.setPassword(null);
        
        logger.info("新增用户成功: username={}, userId={}", user.getUsername(), userId);
        return savedUser;
    }
    
    /**
     * 更新用户信息
     */
    public User updateUser(User user) {
        logger.info("更新用户: userId={}", user.getUserId());
        
        // ============ 输入验证 ============
        StringBuilder validationErrors = new StringBuilder();
        
        // 验证用户ID
        if (user.getUserId() == null || user.getUserId() <= 0) {
            validationErrors.append("用户ID无效");
        }
        
        // 验证用户名
        if (user.getUsername() != null && !user.getUsername().trim().isEmpty()) {
            ValidationResult usernameResult = InputValidator.validateUsername(user.getUsername());
            if (!usernameResult.isValid()) {
                validationErrors.append(String.join("; ", usernameResult.getErrors()));
            } else {
                user.setUsername(usernameResult.getCleanedValue());
            }
        }
        
        // 验证真实姓名
        if (user.getRealName() != null && !user.getRealName().trim().isEmpty()) {
            ValidationResult realNameResult = InputValidator.validateRealName(user.getRealName());
            if (!realNameResult.isValid()) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append(String.join("; ", realNameResult.getErrors()));
            } else {
                user.setRealName(realNameResult.getCleanedValue());
            }
        }
        
        // 验证手机号
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            ValidationResult phoneResult = InputValidator.validatePhone(user.getPhone());
            if (!phoneResult.isValid()) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append(String.join("; ", phoneResult.getErrors()));
            } else if (phoneResult.getCleanedValue() != null) {
                user.setPhone(phoneResult.getCleanedValue());
            }
        }
        
        // 验证邮箱
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            ValidationResult emailResult = InputValidator.validateEmail(user.getEmail());
            if (!emailResult.isValid()) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append(String.join("; ", emailResult.getErrors()));
            } else if (emailResult.getCleanedValue() != null) {
                user.setEmail(emailResult.getCleanedValue());
            }
        }
        
        // 验证备注
        if (user.getRemark() != null && !user.getRemark().trim().isEmpty()) {
            ValidationResult remarkResult = InputValidator.validateRemark(user.getRemark());
            if (!remarkResult.isValid()) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append(String.join("; ", remarkResult.getErrors()));
            } else if (remarkResult.getCleanedValue() != null) {
                user.setRemark(remarkResult.getCleanedValue());
            }
        }
        
        // 验证用户类型
        if (user.getUserType() != null) {
            if (user.getUserType() < 1 || user.getUserType() > 3) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append("用户类型无效");
            }
        }
        
        // 验证部门ID
        if (user.getDeptId() != null) {
            if (user.getDeptId() <= 0) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append("部门ID无效");
            }
        }
        
        // 验证状态
        if (user.getStatus() != null) {
            if (user.getStatus() < 0 || user.getStatus() > 1) {
                if (validationErrors.length() > 0) validationErrors.append("; ");
                validationErrors.append("状态值无效");
            }
        }
        
        // 如果有验证错误，抛出异常
        if (validationErrors.length() > 0) {
            logger.warn("输入验证失败: userId={}, errors={}", user.getUserId(), validationErrors);
            throw new RuntimeException("输入验证失败: " + validationErrors.toString());
        }
        
        // ============ 业务逻辑 ============
        // 检查用户名是否已存在（排除自己）
        if (user.getUsername() != null && !user.getUsername().trim().isEmpty()) {
            if (userDAO.existsUsername(user.getUsername(), user.getUserId())) {
                throw new RuntimeException("用户名已存在");
            }
        }
        
        // 检查手机号是否已存在（排除自己）
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            if (userDAO.existsPhone(user.getPhone(), user.getUserId())) {
                throw new RuntimeException("手机号已存在");
            }
        }
        
        // 更新用户
        int result = userDAO.update(user);
        
        if (result <= 0) {
            throw new RuntimeException("更新用户失败");
        }
        
        // 查询并返回用户信息
        User savedUser = userDAO.findByIdWithDept(user.getUserId());
        savedUser.setPassword(null);
        
        logger.info("更新用户成功: userId={}", user.getUserId());
        return savedUser;
    }
    
    /**
     * 修改密码
     */
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        logger.info("修改密码: userId={}", userId);
        
        // 查询用户
        User user = userDAO.findByIdWithDept(userId);
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        
        // 密码强度校验
        PasswordValidationResult validation = PasswordValidator.validate(newPassword, user.getUsername());
        if (!validation.isValid()) {
            logger.warn("密码强度校验失败: userId={}, errors={}", userId, validation.getErrors());
            throw new RuntimeException("密码不符合要求: " + validation.getMessage());
        }
        
        // 记录密码强度信息
        if (validation.getStrength().getLevel() <= 1) {
            logger.warn("用户密码强度较低: userId={}, strength={}, score={}", 
                userId, validation.getStrength().getDescription(), validation.getScore());
        }
        
        // 加密新密码
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        
        // 更新密码
        int result = userDAO.updatePassword(userId, hashedPassword);
        
        if (result <= 0) {
            throw new RuntimeException("修改密码失败");
        }
        
        logger.info("修改密码成功: userId={}", userId);
        return true;
    }
    
    /**
     * 重置密码
     */
    public boolean resetPassword(Long userId) {
        logger.info("重置密码: userId={}", userId);
        
        // 检查用户是否存在
        User user = userDAO.findByIdWithDept(userId);
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 重置为默认密码 123456
        String hashedPassword = BCrypt.hashpw("123456", BCrypt.gensalt());
        
        int result = userDAO.updatePassword(userId, hashedPassword);
        
        if (result <= 0) {
            throw new RuntimeException("重置密码失败");
        }
        
        logger.info("重置密码成功: userId={}", userId);
        return true;
    }
    
    /**
     * 更新用户状态
     */
    public boolean updateStatus(Long userId, Integer status) {
        logger.info("更新用户状态: userId={}, status={}", userId, status);
        
        int result = userDAO.updateStatus(userId, status);
        
        if (result <= 0) {
            throw new RuntimeException("更新用户状态失败");
        }
        
        logger.info("更新用户状态成功: userId={}, status={}", userId, status);
        return true;
    }
    
    /**
     * 删除用户
     */
    public boolean deleteUser(Long userId) {
        logger.info("删除用户: userId={}", userId);
        
        // 检查用户是否存在
        User user = userDAO.findByIdWithDept(userId);
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        int result = userDAO.delete(userId);
        
        if (result <= 0) {
            throw new RuntimeException("删除用户失败");
        }
        
        logger.info("删除用户成功: userId={}", userId);
        return true;
    }
    
    /**
     * 批量删除用户
     */
    public boolean batchDeleteUsers(List<Long> userIds) {
        logger.info("批量删除用户: userIds={}", userIds);
        
        if (userIds == null || userIds.isEmpty()) {
            return true;
        }
        
        int result = userDAO.batchDelete(userIds);
        
        if (result <= 0) {
            throw new RuntimeException("批量删除用户失败");
        }
        
        logger.info("批量删除用户成功: 数量={}", result);
        return true;
    }
    
    /**
     * 检查用户名是否可用
     */
    public boolean isUsernameAvailable(String username, Long excludeUserId) {
        return !userDAO.existsUsername(username, excludeUserId);
    }
    
    /**
     * 检查手机号是否可用
     */
    public boolean isPhoneAvailable(String phone, Long excludeUserId) {
        return !userDAO.existsPhone(phone, excludeUserId);
    }
    
    /**
     * 检查密码强度
     * @param password 密码
     * @param username 用户名（可选）
     * @return 密码验证结果
     */
    public PasswordValidationResult checkPasswordStrength(String password, String username) {
        return PasswordValidator.validate(password, username);
    }
    
    /**
     * 获取密码提示信息
     */
    public String getPasswordTips() {
        return PasswordValidator.getPasswordTips();
    }
}
