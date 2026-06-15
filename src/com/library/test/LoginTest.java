package com.library.test;

import com.library.dao.UserDAO;
import com.library.model.User;

public class LoginTest {
    public static void main(String[] args) {
        UserDAO userDAO = new UserDAO();
        
        System.out.println("登录测试：");
        System.out.println("----------------------------------------");
        
        // 测试 admin123
        String adminPwd = md5("admin123");
        User admin = userDAO.findByUsernameAndPassword("admin", adminPwd);
        System.out.println("admin + admin123: " + (admin != null ? "成功" : "失败"));
        if (admin != null) {
            System.out.println("  角色: " + (admin.isAdmin() ? "管理员" : "普通用户"));
        }
        
        // 测试 user123
        String userPwd = md5("user123");
        User reader = userDAO.findByUsernameAndPassword("reader", userPwd);
        System.out.println("reader + user123: " + (reader != null ? "成功" : "失败"));
        if (reader != null) {
            System.out.println("  角色: " + (reader.isAdmin() ? "管理员" : "普通用户"));
        }
        
        System.out.println("----------------------------------------");
        System.out.println("测试完成！");
    }
    
    public static String md5(String str) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(str.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                String hex = Integer.toHexString(b & 0xff);
                if (hex.length() == 1) {
                    sb.append("0");
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (Exception e) {
            return str;
        }
    }
}
