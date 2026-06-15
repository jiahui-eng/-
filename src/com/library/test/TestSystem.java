package com.library.test;

import com.library.dao.*;
import com.library.model.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 系统测试类
 * 测试数据库连接和各项功能
 */
public class TestSystem {
    
    private UserDAO userDAO;
    private BookDAO bookDAO;
    private BorrowRecordDAO borrowRecordDAO;
    private BookCategoryDAO categoryDAO;
    
    public TestSystem() {
        userDAO = new UserDAO();
        bookDAO = new BookDAO();
        borrowRecordDAO = new BorrowRecordDAO();
        categoryDAO = new BookCategoryDAO();
    }
    
    public static void main(String[] args) {
        TestSystem test = new TestSystem();
        test.runAllTests();
    }
    
    /**
     * 运行所有测试
     */
    public void runAllTests() {
        System.out.println("========================================");
        System.out.println("       图书管理系统 - 功能测试");
        System.out.println("========================================");
        System.out.println();
        
        testDatabaseConnection();
        testUserLogin();
        testBookSearch();
        testCategoryQuery();
        testBorrowRecordQuery();
        
        System.out.println();
        System.out.println("========================================");
        System.out.println("            测试完成！");
        System.out.println("========================================");
    }
    
    /**
     * 测试数据库连接
     */
    private void testDatabaseConnection() {
        System.out.println("【测试1】数据库连接测试");
        System.out.println("----------------------------------------");
        try {
            com.library.util.DBUtil.getConnection().close();
            System.out.println("✓ 数据库连接成功！");
        } catch (Exception e) {
            System.out.println("✗ 数据库连接失败: " + e.getMessage());
        }
        System.out.println();
    }
    
    /**
     * 测试用户登录
     */
    private void testUserLogin() {
        System.out.println("【测试2】用户登录测试");
        System.out.println("----------------------------------------");
        
        // 测试管理员登录
        User admin = userDAO.findByUsernameAndPassword("admin", "e10adc3949ba59abbe56e057f20f883e");
        if (admin != null && admin.isAdmin()) {
            System.out.println("✓ 管理员登录成功 - 用户名: " + admin.getUsername() + ", 姓名: " + admin.getName());
        } else {
            System.out.println("✗ 管理员登录失败");
        }
        
        // 测试普通用户登录
        User reader = userDAO.findByUsernameAndPassword("reader", "e10adc3949ba59abbe56e057f20f883e");
        if (reader != null && reader.isReader()) {
            System.out.println("✓ 普通用户登录成功 - 用户名: " + reader.getUsername() + ", 姓名: " + reader.getName());
        } else {
            System.out.println("✗ 普通用户登录失败");
        }
        
        // 测试错误密码
        User failUser = userDAO.findByUsernameAndPassword("admin", "wrongpassword");
        if (failUser == null) {
            System.out.println("✓ 错误密码测试通过 - 错误密码无法登录");
        } else {
            System.out.println("✗ 错误密码测试失败");
        }
        System.out.println();
    }
    
    /**
     * 测试图书搜索
     */
    private void testBookSearch() {
        System.out.println("【测试3】图书搜索测试");
        System.out.println("----------------------------------------");
        
        // 获取所有图书
        List<Book> allBooks = bookDAO.findAll();
        System.out.println("图书总数: " + allBooks.size());
        
        // 显示图书列表
        for (Book book : allBooks) {
            System.out.printf("  - %s (ISBN: %s, 作者: %s, 可借: %d/%d)%n",
                book.getTitle(), book.getIsbn(), book.getAuthor(),
                book.getAvailableCount(), book.getTotalCount());
        }
        
        // 测试按书名搜索
        List<Book> javaBooks = bookDAO.searchBooks("Java", null, null);
        System.out.println("搜索'Java'结果: " + javaBooks.size() + " 本");
        
        // 测试按作者搜索
        List<Book> yuHuaBooks = bookDAO.searchBooks(null, "余华", null);
        System.out.println("搜索'余华'结果: " + yuHuaBooks.size() + " 本");
        
        System.out.println();
    }
    
    /**
     * 测试分类查询
     */
    private void testCategoryQuery() {
        System.out.println("【测试4】图书分类测试");
        System.out.println("----------------------------------------");
        
        List<BookCategory> categories = categoryDAO.findAll();
        System.out.println("图书分类总数: " + categories.size());
        
        for (BookCategory cat : categories) {
            System.out.println("  - " + cat.getName() + ": " + cat.getDescription());
        }
        System.out.println();
    }
    
    /**
     * 测试借阅记录查询
     */
    private void testBorrowRecordQuery() {
        System.out.println("【测试5】借阅记录测试");
        System.out.println("----------------------------------------");
        
        // 获取管理员的所有借阅记录（应该为空）
        List<BorrowRecord> adminRecords = borrowRecordDAO.findByUserId(1);
        System.out.println("管理员借阅记录数: " + adminRecords.size());
        
        // 获取普通用户的借阅记录
        List<BorrowRecord> readerRecords = borrowRecordDAO.findByUserId(2);
        System.out.println("普通用户借阅记录数: " + readerRecords.size());
        
        // 获取所有借阅记录
        List<BorrowRecord> allRecords = borrowRecordDAO.findAll();
        System.out.println("系统借阅记录总数: " + allRecords.size());
        System.out.println();
    }
}
