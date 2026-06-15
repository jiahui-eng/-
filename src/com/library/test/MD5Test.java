package com.library.test;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class MD5Test {
    public static void main(String[] args) {
        String[] passwords = {"123456", "admin123", "user123"};
        
        System.out.println("密码MD5对照表：");
        System.out.println("----------------------------------------");
        
        for (String pwd : passwords) {
            String md5 = md5(pwd);
            System.out.println(pwd + " -> " + md5);
        }
    }
    
    public static String md5(String str) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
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
        } catch (NoSuchAlgorithmException e) {
            return str;
        }
    }
}
