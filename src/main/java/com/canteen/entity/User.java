package com.canteen.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户实体类
 * 对应数据库表：sys_user
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // 用户ID
    private Long userId;
    // 用户名
    private String username;
    // 密码(加密存储)
    private String password;
    // 真实姓名
    private String realName;
    // 性别: 0-未知, 1-男, 2-女
    private Integer gender;
    // 手机号
    private String phone;
    // 邮箱
    private String email;
    // 头像URL
    private String avatar;
    // 用户类型: 1-管理员, 2-食堂工作人员, 3-就餐人员
    private Integer userType;
    // 部门/班级ID
    private Long deptId;
    // 状态: 0-禁用, 1-启用
    private Integer status;
    // 创建时间
    private Date createTime;
    // 更新时间
    private Date updateTime;
    // 最后登录时间
    private Date lastLoginTime;
    // 备注
    private String remark;
    
    // 非数据库字段
    // 部门名称
    private String deptName;
    // 用户类型名称
    private String userTypeName;
    // 性别名称
    private String genderName;
    // 状态名称
    private String statusName;
    
    // 构造函数
    public User() {
    }
    
    // Getters and Setters
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getRealName() {
        return realName;
    }
    
    public void setRealName(String realName) {
        this.realName = realName;
    }
    
    public Integer getGender() {
        return gender;
    }
    
    public void setGender(Integer gender) {
        this.gender = gender;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getAvatar() {
        return avatar;
    }
    
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
    
    public Integer getUserType() {
        return userType;
    }
    
    public void setUserType(Integer userType) {
        this.userType = userType;
    }
    
    public Long getDeptId() {
        return deptId;
    }
    
    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public Date getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    
    public Date getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
    
    public Date getLastLoginTime() {
        return lastLoginTime;
    }
    
    public void setLastLoginTime(Date lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }
    
    public String getRemark() {
        return remark;
    }
    
    public void setRemark(String remark) {
        this.remark = remark;
    }
    
    public String getDeptName() {
        return deptName;
    }
    
    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }
    
    public String getUserTypeName() {
        if (userType != null) {
            switch (userType) {
                case 1:
                    return "管理员";
                case 2:
                    return "食堂工作人员";
                case 3:
                    return "就餐人员";
                default:
                    return "未知";
            }
        }
        return userTypeName;
    }
    
    public void setUserTypeName(String userTypeName) {
        this.userTypeName = userTypeName;
    }
    
    public String getGenderName() {
        if (gender != null) {
            switch (gender) {
                case 1:
                    return "男";
                case 2:
                    return "女";
                default:
                    return "未知";
            }
        }
        return genderName;
    }
    
    public void setGenderName(String genderName) {
        this.genderName = genderName;
    }
    
    public String getStatusName() {
        if (status != null) {
            switch (status) {
                case 0:
                    return "禁用";
                case 1:
                    return "启用";
                default:
                    return "未知";
            }
        }
        return statusName;
    }
    
    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", realName='" + realName + '\'' +
                ", gender=" + gender +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", userType=" + userType +
                ", deptId=" + deptId +
                ", status=" + status +
                '}';
    }
}
