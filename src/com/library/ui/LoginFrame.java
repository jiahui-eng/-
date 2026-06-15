package com.library.ui;

import com.library.dao.UserDAO;
import com.library.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 登录界面
 * 提供账号密码验证，根据角色动态加载不同主界面
 */
public class LoginFrame extends JFrame {
    
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private UserDAO userDAO;
    
    public LoginFrame() {
        userDAO = new UserDAO();
        initUI();
    }
    
    /**
     * 初始化登录界面
     */
    private void initUI() {
        setTitle("图书管理系统 - 登录");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        // 创建主面板
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 添加标题
        JLabel lblTitle = new JLabel("图书管理系统");
        lblTitle.setFont(new Font("微软雅黑", Font.BOLD, 24));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);
        
        // 用户名标签和输入框
        JLabel lblUsername = new JLabel("用户名:");
        lblUsername.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(lblUsername, gbc);
        
        txtUsername = new JTextField(20);
        txtUsername.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(txtUsername, gbc);
        
        // 密码标签和输入框
        JLabel lblPassword = new JLabel("密    码:");
        lblPassword.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(lblPassword, gbc);
        
        txtPassword = new JPasswordField(20);
        txtPassword.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(txtPassword, gbc);
        
        // 登录按钮
        JButton btnLogin = new JButton("登录");
        btnLogin.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        btnLogin.setBackground(new Color(66, 133, 244));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBorderPainted(false);
        btnLogin.setFocusPainted(false);
        btnLogin.addActionListener(new LoginActionListener());
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(btnLogin, gbc);
        
        // 提示信息
        JLabel lblHint = new JLabel("初始账号: admin/admin123 或 reader/user123");
        lblHint.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        lblHint.setForeground(Color.GRAY);
        lblHint.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(lblHint, gbc);
        
        add(panel);
    }
    
    /**
     * 登录按钮事件监听器
     */
    private class LoginActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            
            // 验证输入
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(null, "请输入用户名", "提示", JOptionPane.WARNING_MESSAGE);
                txtUsername.requestFocus();
                return;
            }
            
            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(null, "请输入密码", "提示", JOptionPane.WARNING_MESSAGE);
                txtPassword.requestFocus();
                return;
            }
            
            // MD5加密密码
            String encryptedPassword = md5Encrypt(password);
            
            // 查询用户
            User user = userDAO.findByUsernameAndPassword(username, encryptedPassword);
            
            if (user == null) {
                JOptionPane.showMessageDialog(null, "用户名或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 根据角色跳转到不同界面
            dispose();
            if (user.isAdmin()) {
                new AdminMainFrame(user).setVisible(true);
            } else {
                new ReaderMainFrame(user).setVisible(true);
            }
        }
    }
    
    /**
     * MD5加密
     * @param str 原始字符串
     * @return 加密后的字符串
     */
    private String md5Encrypt(String str) {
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
            e.printStackTrace();
            return str;
        }
    }
    
    /**
     * 主方法，启动登录界面
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}
