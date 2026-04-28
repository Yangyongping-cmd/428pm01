package com.canteen.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 输入验证工具类
 * 提供严格的输入验证功能，防止注入攻击和XSS攻击
 */
public class InputValidator {
    private static final Logger logger = LoggerFactory.getLogger(InputValidator.class);
    
    // 验证结果类
    public static class ValidationResult {
        private final boolean valid;
        private final List<String> errors;
        private final String cleanedValue;
        
        public ValidationResult(boolean valid, List<String> errors, String cleanedValue) {
            this.valid = valid;
            this.errors = new ArrayList<>(errors);
            this.cleanedValue = cleanedValue;
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public List<String> getErrors() {
            return new ArrayList<>(errors);
        }
        
        public String getCleanedValue() {
            return cleanedValue;
        }
        
        public String getFirstError() {
            return errors.isEmpty() ? null : errors.get(0);
        }
    }
    
    // ============ 常量定义 ============
    
    // 用户名规则
    public static final int USERNAME_MIN_LENGTH = 3;
    public static final int USERNAME_MAX_LENGTH = 20;
    // 用户名：字母、数字、下划线，首字符必须是字母
    public static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*$");
    
    // 真实姓名规则
    public static final int REALNAME_MIN_LENGTH = 2;
    public static final int REALNAME_MAX_LENGTH = 20;
    // 真实姓名：中文字符、英文字符、点（用于英文名如Mary.Smith）
    public static final Pattern REALNAME_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5a-zA-Z·.]+$");
    
    // 手机号规则（中国大陆手机号）
    public static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    
    // 邮箱规则
    public static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_+.-]+@[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z]{2,}$"
    );
    
    // 密码规则（已在PasswordValidator中定义）
    
    // 备注规则
    public static final int REMARK_MAX_LENGTH = 500;
    
    // XSS危险字符模式
    private static final Pattern XSS_PATTERN = Pattern.compile(
        "<[^>]*>|javascript:|on\\w+\\s*=|expression\\(|eval\\(|alert\\(" +
        "|confirm\\(|prompt\\(|document\\.|window\\.|location\\.|href\\s*=" +
        "|style\\s*=.*expression|base64\\s*,|<\\s*script|<\\s*img|<\\s*iframe" +
        "|<\\s*svg|<\\s*object|<\\s*embed",
        Pattern.CASE_INSENSITIVE
    );
    
    // SQL注入危险字符模式
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
        "('|--|;|\\b(OR|AND)\\b\\s+['\"]?\\d|\\b(UNION|SELECT|INSERT|DELETE|UPDATE|DROP|CREATE|ALTER|TRUNCATE)\\b" +
        "|\\b(EXEC|EXECUTE|SP_|XP_|DECLARE)\\b",
        Pattern.CASE_INSENSITIVE
    );
    
    // HTML特殊字符映射
    private static final java.util.Map<String, String> HTML_ESCAPE_MAP = new java.util.HashMap<>();
    
    static {
        HTML_ESCAPE_MAP.put("&", "&amp;");
        HTML_ESCAPE_MAP.put("<", "&lt;");
        HTML_ESCAPE_MAP.put(">", "&gt;");
        HTML_ESCAPE_MAP.put("\"", "&quot;");
        HTML_ESCAPE_MAP.put("'", "&#39;");
        HTML_ESCAPE_MAP.put("/", "&#47;");
        HTML_ESCAPE_MAP.put("\\", "&#92;");
    }
    
    // ============ 验证方法 ============
    
    /**
     * 验证用户名
     * 规则：3-20个字符，首字符为字母，只能包含字母、数字、下划线
     */
    public static ValidationResult validateUsername(String username) {
        List<String> errors = new ArrayList<>();
        String cleaned = null;
        
        if (username == null || username.trim().isEmpty()) {
            errors.add("用户名不能为空");
            return new ValidationResult(false, errors, null);
        }
        
        cleaned = username.trim();
        
        // 长度检查
        if (cleaned.length() < USERNAME_MIN_LENGTH) {
            errors.add("用户名长度不能少于" + USERNAME_MIN_LENGTH + "个字符");
        }
        if (cleaned.length() > USERNAME_MAX_LENGTH) {
            errors.add("用户名长度不能超过" + USERNAME_MAX_LENGTH + "个字符");
        }
        
        // 格式检查
        if (!USERNAME_PATTERN.matcher(cleaned).matches()) {
            errors.add("用户名必须以字母开头，只能包含字母、数字和下划线");
        }
        
        // 安全检查
        if (containsXSS(cleaned)) {
            errors.add("用户名包含非法字符");
        }
        if (containsSqlInjection(cleaned)) {
            errors.add("用户名包含非法字符");
        }
        
        boolean valid = errors.isEmpty();
        return new ValidationResult(valid, errors, cleaned);
    }
    
    /**
     * 验证真实姓名
     * 规则：2-20个字符，只能包含中文字符、英文字符、点
     */
    public static ValidationResult validateRealName(String realName) {
        List<String> errors = new ArrayList<>();
        String cleaned = null;
        
        if (realName == null || realName.trim().isEmpty()) {
            errors.add("真实姓名不能为空");
            return new ValidationResult(false, errors, null);
        }
        
        cleaned = realName.trim();
        
        // 长度检查
        if (cleaned.length() < REALNAME_MIN_LENGTH) {
            errors.add("真实姓名长度不能少于" + REALNAME_MIN_LENGTH + "个字符");
        }
        if (cleaned.length() > REALNAME_MAX_LENGTH) {
            errors.add("真实姓名长度不能超过" + REALNAME_MAX_LENGTH + "个字符");
        }
        
        // 格式检查
        if (!REALNAME_PATTERN.matcher(cleaned).matches()) {
            errors.add("真实姓名只能包含中文字符、英文字符和点");
        }
        
        // 安全检查
        if (containsXSS(cleaned)) {
            errors.add("真实姓名包含非法字符");
        }
        if (containsSqlInjection(cleaned)) {
            errors.add("真实姓名包含非法字符");
        }
        
        boolean valid = errors.isEmpty();
        return new ValidationResult(valid, errors, cleaned);
    }
    
    /**
     * 验证手机号
     * 规则：中国大陆手机号格式
     */
    public static ValidationResult validatePhone(String phone) {
        List<String> errors = new ArrayList<>();
        String cleaned = null;
        
        // 手机号允许为空（不是必填项时）
        if (phone == null || phone.trim().isEmpty()) {
            return new ValidationResult(true, errors, null);
        }
        
        cleaned = phone.trim();
        
        // 移除可能的分隔符
        cleaned = cleaned.replace("-", "").replace(" ", "").replace("+", "");
        
        // 格式检查
        if (!PHONE_PATTERN.matcher(cleaned).matches()) {
            errors.add("请输入正确的手机号格式");
        }
        
        // 安全检查
        if (containsXSS(cleaned)) {
            errors.add("手机号包含非法字符");
        }
        if (containsSqlInjection(cleaned)) {
            errors.add("手机号包含非法字符");
        }
        
        boolean valid = errors.isEmpty();
        return new ValidationResult(valid, errors, cleaned);
    }
    
    /**
     * 验证邮箱
     * 规则：标准邮箱格式
     */
    public static ValidationResult validateEmail(String email) {
        List<String> errors = new ArrayList<>();
        String cleaned = null;
        
        // 邮箱允许为空
        if (email == null || email.trim().isEmpty()) {
            return new ValidationResult(true, errors, null);
        }
        
        cleaned = email.trim();
        
        // 长度检查（RFC 5321规定邮箱本地部分最多64字符，域名最多255字符）
        if (cleaned.length() > 254) {
            errors.add("邮箱地址过长");
        }
        
        // 格式检查
        if (!EMAIL_PATTERN.matcher(cleaned).matches()) {
            errors.add("请输入正确的邮箱格式");
        }
        
        // 安全检查
        if (containsXSS(cleaned)) {
            errors.add("邮箱包含非法字符");
        }
        if (containsSqlInjection(cleaned)) {
            errors.add("邮箱包含非法字符");
        }
        
        boolean valid = errors.isEmpty();
        return new ValidationResult(valid, errors, cleaned);
    }
    
    /**
     * 验证备注
     * 规则：最多500字符，清理危险字符
     */
    public static ValidationResult validateRemark(String remark) {
        List<String> errors = new ArrayList<>();
        String cleaned = null;
        
        if (remark == null || remark.trim().isEmpty()) {
            return new ValidationResult(true, errors, null);
        }
        
        cleaned = remark.trim();
        
        // 长度检查
        if (cleaned.length() > REMARK_MAX_LENGTH) {
            errors.add("备注长度不能超过" + REMARK_MAX_LENGTH + "个字符");
        }
        
        // 安全检查
        if (containsXSS(cleaned)) {
            errors.add("备注包含非法字符，请移除HTML标签和脚本");
        }
        if (containsSqlInjection(cleaned)) {
            errors.add("备注包含非法字符");
        }
        
        // 清理HTML标签
        cleaned = stripHtml(cleaned);
        
        boolean valid = errors.isEmpty();
        return new ValidationResult(valid, errors, cleaned);
    }
    
    /**
     * 验证整数（如用户类型、状态等）
     */
    public static ValidationResult validateInteger(String value, int min, int max, String fieldName) {
        List<String> errors = new ArrayList<>();
        Integer cleaned = null;
        
        if (value == null || value.trim().isEmpty()) {
            return new ValidationResult(true, errors, null);
        }
        
        try {
            cleaned = Integer.parseInt(value.trim());
            
            if (cleaned < min || cleaned > max) {
                errors.add(fieldName + "必须在" + min + "和" + max + "之间");
            }
        } catch (NumberFormatException e) {
            errors.add(fieldName + "必须是有效的整数");
        }
        
        boolean valid = errors.isEmpty();
        return new ValidationResult(valid, errors, cleaned != null ? cleaned.toString() : null);
    }
    
    /**
     * 验证长整数（如ID）
     */
    public static ValidationResult validateLong(String value, long min, String fieldName) {
        List<String> errors = new ArrayList<>();
        Long cleaned = null;
        
        if (value == null || value.trim().isEmpty()) {
            return new ValidationResult(true, errors, null);
        }
        
        try {
            cleaned = Long.parseLong(value.trim());
            
            if (cleaned < min) {
                errors.add(fieldName + "必须大于等于" + min);
            }
        } catch (NumberFormatException e) {
            errors.add(fieldName + "必须是有效的数字");
        }
        
        boolean valid = errors.isEmpty();
        return new ValidationResult(valid, errors, cleaned != null ? cleaned.toString() : null);
    }
    
    // ============ 安全检查方法 ============
    
    /**
     * 检查是否包含XSS危险字符
     */
    public static boolean containsXSS(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        return XSS_PATTERN.matcher(value).find();
    }
    
    /**
     * 检查是否包含SQL注入危险字符
     */
    public static boolean containsSqlInjection(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        // 注意：使用PreparedStatement可以防止SQL注入，但这里做额外的安全检查
        return SQL_INJECTION_PATTERN.matcher(value).find();
    }
    
    /**
     * 移除HTML标签
     */
    public static String stripHtml(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        // 移除所有HTML标签
        return value.replaceAll("<[^>]*>", "");
    }
    
    /**
     * 转义HTML特殊字符
     */
    public static String escapeHtml(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        
        StringBuilder result = new StringBuilder();
        for (char c : value.toCharArray()) {
            String entity = HTML_ESCAPE_MAP.get(String.valueOf(c));
            if (entity != null) {
                result.append(entity);
            } else {
                result.append(c);
            }
        }
        
        return result.toString();
    }
    
    /**
     * 清理输入字符串（通用清理）
     * 1. 去除首尾空白
     * 2. 移除HTML标签
     * 3. 转义HTML特殊字符
     */
    public static String sanitize(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        
        // 去除首尾空白
        String result = value.trim();
        
        // 移除HTML标签
        result = stripHtml(result);
        
        // 转义HTML特殊字符
        result = escapeHtml(result);
        
        return result;
    }
    
    /**
     * 验证并清理用户对象的所有字段
     */
    public static ValidationResult validateUser(String username, String realName, 
                                                  String phone, String email, String remark) {
        List<String> errors = new ArrayList<>();
        
        // 验证用户名
        ValidationResult usernameResult = validateUsername(username);
        if (!usernameResult.isValid()) {
            errors.addAll(usernameResult.getErrors());
        }
        
        // 验证真实姓名
        ValidationResult realNameResult = validateRealName(realName);
        if (!realNameResult.isValid()) {
            errors.addAll(realNameResult.getErrors());
        }
        
        // 验证手机号
        ValidationResult phoneResult = validatePhone(phone);
        if (!phoneResult.isValid()) {
            errors.addAll(phoneResult.getErrors());
        }
        
        // 验证邮箱
        ValidationResult emailResult = validateEmail(email);
        if (!emailResult.isValid()) {
            errors.addAll(emailResult.getErrors());
        }
        
        // 验证备注
        ValidationResult remarkResult = validateRemark(remark);
        if (!remarkResult.isValid()) {
            errors.addAll(remarkResult.getErrors());
        }
        
        boolean valid = errors.isEmpty();
        
        // 构建清理后的值（这里返回null，因为是多个字段的验证）
        return new ValidationResult(valid, errors, null);
    }
}
