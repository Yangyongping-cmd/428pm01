package com.canteen.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 密码强度校验工具类
 * 提供密码强度检测和验证功能
 */
public class PasswordValidator {
    
    // 密码最小长度
    public static final int MIN_LENGTH = 8;
    // 密码最大长度
    public static final int MAX_LENGTH = 20;
    
    // 常见弱密码列表
    private static final List<String> WEAK_PASSWORDS = Arrays.asList(
        "123456", "123456789", "qwerty", "password",
        "12345678", "111111", "123123", "abc123",
        "1234567", "password1", "1234567890", "000000",
        "12345", "1234", "123456a", "admin",
        "admin123", "root", "root123", "test",
        "test123", "guest", "guest123", "user",
        "user123", "123", "666666", "888888",
        "password123", "p@ssword", "Passw0rd", "letmein",
        "monkey", "dragon", "master", "hello",
        "freedom", "whatever", "qazwsx", "trustno1"
    );
    
    // 正则表达式
    private static final Pattern HAS_LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern HAS_UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern HAS_DIGIT = Pattern.compile("[0-9]");
    private static final Pattern HAS_SPECIAL = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");
    private static final Pattern HAS_WHITESPACE = Pattern.compile("\\s");
    
    // 连续字符模式
    private static final Pattern CONSECUTIVE_LETTERS = Pattern.compile("(abc|bcd|cde|def|efg|fgh|ghi|hij|ijk|jkl|klm|lmn|mno|nop|opq|pqr|qrs|rst|stu|tuv|uvw|vwx|wxy|xyz)", Pattern.CASE_INSENSITIVE);
    private static final Pattern CONSECUTIVE_NUMBERS = Pattern.compile("(012|123|234|345|456|567|678|789|890|987|876|765|654|543|432|321|210)");
    private static final Pattern REPEATED_CHARS = Pattern.compile("(.)\\1{2,}");
    
    /**
     * 密码强度等级
     */
    public enum PasswordStrength {
        WEAK(0, "弱"),
        FAIR(1, "一般"),
        GOOD(2, "良好"),
        STRONG(3, "强"),
        VERY_STRONG(4, "非常强");
        
        private final int level;
        private final String description;
        
        PasswordStrength(int level, String description) {
            this.level = level;
            this.description = description;
        }
        
        public int getLevel() {
            return level;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 密码验证结果
     */
    public static class PasswordValidationResult {
        private final boolean valid;
        private final PasswordStrength strength;
        private final List<String> errors;
        private final List<String> warnings;
        private final int score;
        
        public PasswordValidationResult(boolean valid, PasswordStrength strength, 
                                         List<String> errors, List<String> warnings, int score) {
            this.valid = valid;
            this.strength = strength;
            this.errors = errors;
            this.warnings = warnings;
            this.score = score;
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public PasswordStrength getStrength() {
            return strength;
        }
        
        public List<String> getErrors() {
            return new ArrayList<>(errors);
        }
        
        public List<String> getWarnings() {
            return new ArrayList<>(warnings);
        }
        
        public int getScore() {
            return score;
        }
        
        public String getMessage() {
            if (valid) {
                return "密码强度: " + strength.getDescription() + " (得分: " + score + "/100)";
            } else {
                return String.join("; ", errors);
            }
        }
    }
    
    /**
     * 验证密码
     * @param password 密码
     * @param username 用户名（可选，用于检查密码是否包含用户名）
     * @return 验证结果
     */
    public static PasswordValidationResult validate(String password, String username) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        int score = 0;
        
        // 1. 检查空密码
        if (password == null || password.isEmpty()) {
            errors.add("密码不能为空");
            return new PasswordValidationResult(false, PasswordStrength.WEAK, errors, warnings, 0);
        }
        
        // 2. 检查长度
        if (password.length() < MIN_LENGTH) {
            errors.add("密码长度不能少于" + MIN_LENGTH + "个字符");
        } else if (password.length() > MAX_LENGTH) {
            errors.add("密码长度不能超过" + MAX_LENGTH + "个字符");
        } else {
            // 长度加分
            score += 10;
            if (password.length() >= 12) {
                score += 10;
            }
        }
        
        // 3. 检查是否包含空格
        if (HAS_WHITESPACE.matcher(password).find()) {
            errors.add("密码不能包含空格");
        }
        
        // 4. 检查是否为弱密码
        if (WEAK_PASSWORDS.contains(password.toLowerCase())) {
            errors.add("密码过于简单，请使用更复杂的密码");
        }
        
        // 5. 检查是否包含用户名
        if (username != null && !username.isEmpty()) {
            if (password.toLowerCase().contains(username.toLowerCase())) {
                errors.add("密码不能包含用户名");
            }
        }
        
        // 6. 检查字符类型多样性
        boolean hasLowercase = HAS_LOWERCASE.matcher(password).find();
        boolean hasUppercase = HAS_UPPERCASE.matcher(password).find();
        boolean hasDigit = HAS_DIGIT.matcher(password).find();
        boolean hasSpecial = HAS_SPECIAL.matcher(password).find();
        
        int typeCount = 0;
        if (hasLowercase) typeCount++;
        if (hasUppercase) typeCount++;
        if (hasDigit) typeCount++;
        if (hasSpecial) typeCount++;
        
        if (typeCount < 2) {
            errors.add("密码需要包含至少2种不同类型的字符（大小写字母、数字、特殊字符）");
        }
        
        // 字符类型加分
        score += typeCount * 15;
        
        // 7. 检查连续字符
        if (CONSECUTIVE_LETTERS.matcher(password).find()) {
            warnings.add("密码包含连续字母序列，建议修改");
            score -= 5;
        }
        
        if (CONSECUTIVE_NUMBERS.matcher(password).find()) {
            warnings.add("密码包含连续数字序列，建议修改");
            score -= 5;
        }
        
        // 8. 检查重复字符
        if (REPEATED_CHARS.matcher(password).find()) {
            warnings.add("密码包含重复字符（3个或以上相同字符），建议修改");
            score -= 5;
        }
        
        // 9. 额外加分项
        if (password.length() >= 10 && typeCount >= 3) {
            score += 10;
        }
        
        if (hasSpecial) {
            score += 10;
        }
        
        // 确保分数在0-100范围内
        score = Math.max(0, Math.min(100, score));
        
        // 确定强度等级
        PasswordStrength strength;
        if (score < 30) {
            strength = PasswordStrength.WEAK;
        } else if (score < 50) {
            strength = PasswordStrength.FAIR;
        } else if (score < 70) {
            strength = PasswordStrength.GOOD;
        } else if (score < 90) {
            strength = PasswordStrength.STRONG;
        } else {
            strength = PasswordStrength.VERY_STRONG;
        }
        
        // 如果有错误，则视为无效密码
        boolean valid = errors.isEmpty();
        
        // 如果强度是弱，也需要警告
        if (strength == PasswordStrength.WEAK && valid) {
            warnings.add("密码强度为弱，建议使用更强的密码");
        }
        
        return new PasswordValidationResult(valid, strength, errors, warnings, score);
    }
    
    /**
     * 简化版验证（仅检查最小要求）
     */
    public static PasswordValidationResult validate(String password) {
        return validate(password, null);
    }
    
    /**
     * 获取密码强度描述
     */
    public static String getStrengthDescription(String password) {
        PasswordValidationResult result = validate(password);
        return result.getStrength().getDescription();
    }
    
    /**
     * 检查密码是否满足最小要求
     */
    public static boolean isValid(String password) {
        return validate(password).isValid();
    }
    
    /**
     * 获取密码提示信息
     */
    public static String getPasswordTips() {
        return "密码要求：\n" +
               "1. 长度为 " + MIN_LENGTH + "-" + MAX_LENGTH + " 个字符\n" +
               "2. 包含至少2种不同类型的字符（大小写字母、数字、特殊字符）\n" +
               "3. 不能是常见弱密码\n" +
               "4. 不能包含空格\n" +
               "建议：使用大小写字母、数字和特殊字符的组合，长度12位以上";
    }
    
    /**
     * 生成随机强密码
     * @param length 密码长度
     * @return 随机密码
     */
    public static String generateStrongPassword(int length) {
        if (length < MIN_LENGTH) {
            length = MIN_LENGTH;
        }
        
        String lowercase = "abcdefghijklmnopqrstuvwxyz";
        String uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String digits = "0123456789";
        String special = "!@#$%^&*()_+-=[]{}|;:,.<>?";
        
        String allChars = lowercase + uppercase + digits + special;
        StringBuilder password = new StringBuilder();
        
        // 确保包含至少每种类型的字符
        password.append(lowercase.charAt((int) (Math.random() * lowercase.length())));
        password.append(uppercase.charAt((int) (Math.random() * uppercase.length())));
        password.append(digits.charAt((int) (Math.random() * digits.length())));
        password.append(special.charAt((int) (Math.random() * special.length())));
        
        // 填充剩余字符
        for (int i = 4; i < length; i++) {
            password.append(allChars.charAt((int) (Math.random() * allChars.length())));
        }
        
        // 打乱顺序
        char[] chars = password.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        
        return new String(chars);
    }
}
