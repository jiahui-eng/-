package com.library.model;

import java.util.Date;

/**
 * 用户实体类
 * 对应数据库user表
 */
public class User {
    
    /** 用户ID */
    private Integer id;
    
    /** 用户名 */
    private String username;
    
    /** 密码 */
    private String password;
    
    /** 真实姓名 */
    private String name;
    
    /** 邮箱 */
    private String email;
    
    /** 手机号 */
    private String phone;
    
    /** 角色：1-管理员，2-普通用户 */
    private Integer role;
    
    /** 状态：0-禁用，1-启用 */
    private Integer status;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 更新时间 */
    private Date updateTime;
    
    /** 角色常量定义 */
    public static final int ROLE_ADMIN = 1;
    public static final int ROLE_READER = 2;
    
    /** 状态常量定义 */
    public static final int STATUS_DISABLED = 0;
    public static final int STATUS_ENABLED = 1;
    
    // 空构造函数
    public User() {}
    
    // 带参数构造函数
    public User(String username, String password, String name, Integer role) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.role = role;
        this.status = STATUS_ENABLED;
    }
    
    // Getters and Setters
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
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
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public Integer getRole() {
        return role;
    }
    
    public void setRole(Integer role) {
        this.role = role;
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
    
    /**
     * 判断是否为管理员
     * @return true-管理员，false-普通用户
     */
    public boolean isAdmin() {
        return ROLE_ADMIN == this.role;
    }
    
    /**
     * 判断是否为普通读者
     * @return true-普通读者，false-管理员
     */
    public boolean isReader() {
        return ROLE_READER == this.role;
    }
    
    /**
     * 判断用户是否启用
     * @return true-已启用，false-已禁用
     */
    public boolean isEnabled() {
        return STATUS_ENABLED == this.status;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", name='" + name + '\'' +
                ", role=" + role +
                ", status=" + status +
                '}';
    }
}
