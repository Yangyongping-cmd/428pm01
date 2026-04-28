package com.canteen.servlet;

import com.canteen.entity.User;
import com.canteen.service.UserService;
import com.canteen.util.JsonUtil;
import com.canteen.util.PageResult;
import com.canteen.util.PasswordValidator;
import com.canteen.util.PasswordValidator.PasswordValidationResult;
import com.canteen.util.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户管理Servlet
 * 处理用户相关的所有请求
 */
@WebServlet("/api/user")
public class UserServlet extends BaseServlet {
    private static final Logger logger = LoggerFactory.getLogger(UserServlet.class);
    
    private UserService userService = new UserService();
    
    /**
     * 用户登录
     */
    public void login(HttpServletRequest request, HttpServletResponse response) {
        logger.info("用户登录请求");
        
        try {
            // 读取请求体
            String jsonBody = readJsonBody(request);
            User loginUser = JsonUtil.fromJson(jsonBody, User.class);
            
            if (loginUser == null) {
                // 尝试从参数获取
                loginUser = new User();
                loginUser.setUsername(getStringParam(request, "username", null));
                loginUser.setPassword(getStringParam(request, "password", null));
            }
            
            // 参数校验
            if (loginUser.getUsername() == null || loginUser.getUsername().trim().isEmpty()) {
                writeJson(response, Result.badRequest("用户名不能为空"));
                return;
            }
            if (loginUser.getPassword() == null || loginUser.getPassword().isEmpty()) {
                writeJson(response, Result.badRequest("密码不能为空"));
                return;
            }
            
            // 调用服务层登录
            User user = userService.login(loginUser.getUsername(), loginUser.getPassword());
            
            if (user != null) {
                // 登录成功，保存到Session
                HttpSession session = request.getSession();
                session.setAttribute("currentUser", user);
                session.setAttribute("userId", user.getUserId());
                
                // 设置Session超时时间（30分钟）
                session.setMaxInactiveInterval(30 * 60);
                
                logger.info("用户登录成功: userId={}, username={}", user.getUserId(), user.getUsername());
                writeJson(response, Result.success("登录成功", user));
            } else {
                logger.warn("用户登录失败: username={}", loginUser.getUsername());
                writeJson(response, Result.fail("用户名或密码错误"));
            }
            
        } catch (IOException e) {
            logger.error("登录处理失败", e);
            writeJson(response, Result.fail("登录失败: " + e.getMessage()));
        }
    }
    
    /**
     * 用户退出登录
     */
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        logger.info("用户退出登录请求");
        
        try {
            HttpSession session = request.getSession(false);
            if (session != null) {
                User user = (User) session.getAttribute("currentUser");
                if (user != null) {
                    logger.info("用户退出登录: userId={}, username={}", user.getUserId(), user.getUsername());
                }
                session.invalidate();
            }
            
            writeJson(response, Result.success("退出成功"));
            
        } catch (Exception e) {
            logger.error("退出登录处理失败", e);
            writeJson(response, Result.fail("退出失败: " + e.getMessage()));
        }
    }
    
    /**
     * 用户注册
     */
    public void register(HttpServletRequest request, HttpServletResponse response) {
        logger.info("用户注册请求");
        
        try {
            // 读取请求体
            String jsonBody = readJsonBody(request);
            User user = JsonUtil.fromJson(jsonBody, User.class);
            
            if (user == null) {
                // 尝试从参数获取
                user = getRequestObject(request, User.class);
            }
            
            // 参数校验
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                writeJson(response, Result.badRequest("用户名不能为空"));
                return;
            }
            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                writeJson(response, Result.badRequest("密码不能为空"));
                return;
            }
            if (user.getRealName() == null || user.getRealName().trim().isEmpty()) {
                writeJson(response, Result.badRequest("真实姓名不能为空"));
                return;
            }
            
            // 调用服务层注册
            User registeredUser = userService.register(user);
            
            logger.info("用户注册成功: userId={}, username={}", registeredUser.getUserId(), registeredUser.getUsername());
            writeJson(response, Result.success("注册成功", registeredUser));
            
        } catch (Exception e) {
            logger.error("注册处理失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
    
    /**
     * 获取当前登录用户信息
     */
    public void getCurrentUser(HttpServletRequest request, HttpServletResponse response) {
        logger.info("获取当前用户信息请求");
        
        try {
            HttpSession session = request.getSession(false);
            if (session == null) {
                writeJson(response, Result.unauthorized());
                return;
            }
            
            User user = (User) session.getAttribute("currentUser");
            if (user == null) {
                writeJson(response, Result.unauthorized());
                return;
            }
            
            // 重新查询最新的用户信息
            User latestUser = userService.getUserById(user.getUserId());
            
            writeJson(response, Result.success(latestUser));
            
        } catch (Exception e) {
            logger.error("获取当前用户信息失败", e);
            writeJson(response, Result.fail("获取用户信息失败: " + e.getMessage()));
        }
    }
    
    /**
     * 分页查询用户列表
     */
    public void list(HttpServletRequest request, HttpServletResponse response) {
        logger.info("分页查询用户列表请求");
        
        try {
            // 获取分页参数
            int pageNum = getIntParam(request, "pageNum", 1);
            int pageSize = getIntParam(request, "pageSize", 10);
            
            // 获取查询条件
            String username = getStringParam(request, "username", null);
            Integer userType = getIntegerParam(request, "userType");
            Integer status = getIntegerParam(request, "status");
            Long deptId = getLongParamNullable(request, "deptId");
            
            // 调用服务层查询
            PageResult<User> pageResult = userService.getUserPage(
                    pageNum, pageSize, username, userType, status, deptId);
            
            writeJson(response, Result.success(pageResult));
            
        } catch (Exception e) {
            logger.error("查询用户列表失败", e);
            writeJson(response, Result.fail("查询失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据ID查询用户详情
     */
    public void getById(HttpServletRequest request, HttpServletResponse response) {
        logger.info("根据ID查询用户详情请求");
        
        try {
            Long userId = getLongParamNullable(request, "userId");
            
            if (userId == null) {
                writeJson(response, Result.badRequest("用户ID不能为空"));
                return;
            }
            
            User user = userService.getUserById(userId);
            
            if (user == null) {
                writeJson(response, Result.fail("用户不存在"));
            } else {
                writeJson(response, Result.success(user));
            }
            
        } catch (Exception e) {
            logger.error("查询用户详情失败", e);
            writeJson(response, Result.fail("查询失败: " + e.getMessage()));
        }
    }
    
    /**
     * 新增用户
     */
    public void add(HttpServletRequest request, HttpServletResponse response) {
        logger.info("新增用户请求");
        
        try {
            // 读取请求体
            String jsonBody = readJsonBody(request);
            User user = JsonUtil.fromJson(jsonBody, User.class);
            
            if (user == null) {
                user = getRequestObject(request, User.class);
            }
            
            // 参数校验
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                writeJson(response, Result.badRequest("用户名不能为空"));
                return;
            }
            if (user.getRealName() == null || user.getRealName().trim().isEmpty()) {
                writeJson(response, Result.badRequest("真实姓名不能为空"));
                return;
            }
            
            // 调用服务层新增
            User savedUser = userService.addUser(user);
            
            logger.info("新增用户成功: userId={}", savedUser.getUserId());
            writeJson(response, Result.success("新增成功", savedUser));
            
        } catch (Exception e) {
            logger.error("新增用户失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
    
    /**
     * 更新用户
     */
    public void update(HttpServletRequest request, HttpServletResponse response) {
        logger.info("更新用户请求");
        
        try {
            // 读取请求体
            String jsonBody = readJsonBody(request);
            User user = JsonUtil.fromJson(jsonBody, User.class);
            
            if (user == null) {
                user = getRequestObject(request, User.class);
            }
            
            // 参数校验
            if (user.getUserId() == null) {
                writeJson(response, Result.badRequest("用户ID不能为空"));
                return;
            }
            
            // 调用服务层更新
            User updatedUser = userService.updateUser(user);
            
            logger.info("更新用户成功: userId={}", updatedUser.getUserId());
            writeJson(response, Result.success("更新成功", updatedUser));
            
        } catch (Exception e) {
            logger.error("更新用户失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
    
    /**
     * 修改密码
     */
    public void changePassword(HttpServletRequest request, HttpServletResponse response) {
        logger.info("修改密码请求");
        
        try {
            // 获取当前登录用户
            HttpSession session = request.getSession(false);
            if (session == null) {
                writeJson(response, Result.unauthorized());
                return;
            }
            
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                writeJson(response, Result.unauthorized());
                return;
            }
            
            // 读取请求参数
            String oldPassword = getStringParam(request, "oldPassword", null);
            String newPassword = getStringParam(request, "newPassword", null);
            
            // 尝试从JSON读取
            if (oldPassword == null || newPassword == null) {
                String jsonBody = readJsonBody(request);
                if (jsonBody != null && !jsonBody.isEmpty()) {
                    java.util.Map<String, Object> map = JsonUtil.parseObject(jsonBody);
                    if (map != null) {
                        oldPassword = (String) map.get("oldPassword");
                        newPassword = (String) map.get("newPassword");
                    }
                }
            }
            
            // 参数校验
            if (oldPassword == null || oldPassword.isEmpty()) {
                writeJson(response, Result.badRequest("原密码不能为空"));
                return;
            }
            if (newPassword == null || newPassword.isEmpty()) {
                writeJson(response, Result.badRequest("新密码不能为空"));
                return;
            }
            
            // 调用服务层修改密码
            boolean success = userService.changePassword(currentUser.getUserId(), oldPassword, newPassword);
            
            if (success) {
                logger.info("修改密码成功: userId={}", currentUser.getUserId());
                writeJson(response, Result.success("密码修改成功"));
            } else {
                writeJson(response, Result.fail("密码修改失败"));
            }
            
        } catch (Exception e) {
            logger.error("修改密码失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
    
    /**
     * 重置密码
     */
    public void resetPassword(HttpServletRequest request, HttpServletResponse response) {
        logger.info("重置密码请求");
        
        try {
            Long userId = getLongParamNullable(request, "userId");
            
            if (userId == null) {
                writeJson(response, Result.badRequest("用户ID不能为空"));
                return;
            }
            
            // 调用服务层重置密码
            boolean success = userService.resetPassword(userId);
            
            if (success) {
                logger.info("重置密码成功: userId={}", userId);
                writeJson(response, Result.success("密码已重置为默认密码: 123456"));
            } else {
                writeJson(response, Result.fail("重置密码失败"));
            }
            
        } catch (Exception e) {
            logger.error("重置密码失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
    
    /**
     * 更新用户状态
     */
    public void updateStatus(HttpServletRequest request, HttpServletResponse response) {
        logger.info("更新用户状态请求");
        
        try {
            Long userId = getLongParamNullable(request, "userId");
            Integer status = getIntegerParam(request, "status");
            
            if (userId == null) {
                writeJson(response, Result.badRequest("用户ID不能为空"));
                return;
            }
            if (status == null) {
                writeJson(response, Result.badRequest("状态不能为空"));
                return;
            }
            
            // 调用服务层更新状态
            boolean success = userService.updateStatus(userId, status);
            
            if (success) {
                logger.info("更新用户状态成功: userId={}, status={}", userId, status);
                writeJson(response, Result.success("状态更新成功"));
            } else {
                writeJson(response, Result.fail("状态更新失败"));
            }
            
        } catch (Exception e) {
            logger.error("更新用户状态失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
    
    /**
     * 删除用户
     */
    public void delete(HttpServletRequest request, HttpServletResponse response) {
        logger.info("删除用户请求");
        
        try {
            Long userId = getLongParamNullable(request, "userId");
            
            if (userId == null) {
                writeJson(response, Result.badRequest("用户ID不能为空"));
                return;
            }
            
            // 调用服务层删除
            boolean success = userService.deleteUser(userId);
            
            if (success) {
                logger.info("删除用户成功: userId={}", userId);
                writeJson(response, Result.success("删除成功"));
            } else {
                writeJson(response, Result.fail("删除失败"));
            }
            
        } catch (Exception e) {
            logger.error("删除用户失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
    
    /**
     * 批量删除用户
     */
    public void batchDelete(HttpServletRequest request, HttpServletResponse response) {
        logger.info("批量删除用户请求");
        
        try {
            // 读取请求体
            String jsonBody = readJsonBody(request);
            List<Long> userIds = null;
            
            if (jsonBody != null && !jsonBody.isEmpty()) {
                userIds = JsonUtil.fromJsonList(jsonBody, Long.class);
            }
            
            // 尝试从参数获取
            if (userIds == null || userIds.isEmpty()) {
                String idsStr = getStringParam(request, "userIds", null);
                if (idsStr != null && !idsStr.isEmpty()) {
                    String[] idsArray = idsStr.split(",");
                    userIds = Arrays.stream(idsArray)
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .map(Long::parseLong)
                            .collect(Collectors.toList());
                }
            }
            
            if (userIds == null || userIds.isEmpty()) {
                writeJson(response, Result.badRequest("用户ID列表不能为空"));
                return;
            }
            
            // 调用服务层批量删除
            boolean success = userService.batchDeleteUsers(userIds);
            
            if (success) {
                logger.info("批量删除用户成功: 数量={}", userIds.size());
                writeJson(response, Result.success("批量删除成功"));
            } else {
                writeJson(response, Result.fail("批量删除失败"));
            }
            
        } catch (Exception e) {
            logger.error("批量删除用户失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
    
    /**
     * 检查用户名是否可用
     */
    public void checkUsername(HttpServletRequest request, HttpServletResponse response) {
        logger.info("检查用户名可用性请求");
        
        try {
            String username = getStringParam(request, "username", null);
            Long excludeUserId = getLongParamNullable(request, "excludeUserId");
            
            if (username == null || username.trim().isEmpty()) {
                writeJson(response, Result.badRequest("用户名不能为空"));
                return;
            }
            
            boolean available = userService.isUsernameAvailable(username, excludeUserId);
            
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("available", available);
            result.put("username", username);
            
            writeJson(response, Result.success(result));
            
        } catch (Exception e) {
            logger.error("检查用户名可用性失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
    
    /**
     * 检查手机号是否可用
     */
    public void checkPhone(HttpServletRequest request, HttpServletResponse response) {
        logger.info("检查手机号可用性请求");
        
        try {
            String phone = getStringParam(request, "phone", null);
            Long excludeUserId = getLongParamNullable(request, "excludeUserId");
            
            if (phone == null || phone.trim().isEmpty()) {
                writeJson(response, Result.badRequest("手机号不能为空"));
                return;
            }
            
            boolean available = userService.isPhoneAvailable(phone, excludeUserId);
            
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("available", available);
            result.put("phone", phone);
            
            writeJson(response, Result.success(result));
            
        } catch (Exception e) {
            logger.error("检查手机号可用性失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
    
    /**
     * 检查密码强度
     */
    public void checkPasswordStrength(HttpServletRequest request, HttpServletResponse response) {
        logger.info("检查密码强度请求");
        
        try {
            // 从请求参数获取
            String password = getStringParam(request, "password", null);
            String username = getStringParam(request, "username", null);
            
            // 尝试从JSON获取
            if (password == null || password.isEmpty()) {
                String jsonBody = readJsonBody(request);
                if (jsonBody != null && !jsonBody.isEmpty()) {
                    java.util.Map<String, Object> map = JsonUtil.parseObject(jsonBody);
                    if (map != null) {
                        password = (String) map.get("password");
                        username = (String) map.get("username");
                    }
                }
            }
            
            if (password == null || password.isEmpty()) {
                writeJson(response, Result.badRequest("密码不能为空"));
                return;
            }
            
            // 检查密码强度
            PasswordValidationResult validation = userService.checkPasswordStrength(password, username);
            
            // 构建返回结果
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("valid", validation.isValid());
            result.put("strength", validation.getStrength().getDescription());
            result.put("strengthLevel", validation.getStrength().getLevel());
            result.put("score", validation.getScore());
            result.put("errors", validation.getErrors());
            result.put("warnings", validation.getWarnings());
            result.put("message", validation.getMessage());
            
            writeJson(response, Result.success(result));
            
        } catch (Exception e) {
            logger.error("检查密码强度失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
    
    /**
     * 获取密码提示信息
     */
    public void getPasswordTips(HttpServletRequest request, HttpServletResponse response) {
        logger.info("获取密码提示信息请求");
        
        try {
            String tips = userService.getPasswordTips();
            
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("tips", tips);
            result.put("minLength", PasswordValidator.MIN_LENGTH);
            result.put("maxLength", PasswordValidator.MAX_LENGTH);
            
            writeJson(response, Result.success(result));
            
        } catch (Exception e) {
            logger.error("获取密码提示信息失败", e);
            writeJson(response, Result.fail(e.getMessage()));
        }
    }
}
