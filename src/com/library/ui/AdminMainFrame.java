package com.library.ui;

import com.library.dao.BookCategoryDAO;
import com.library.dao.BookDAO;
import com.library.dao.BorrowRecordDAO;
import com.library.dao.UserDAO;
import com.library.model.Book;
import com.library.model.BookCategory;
import com.library.model.BorrowRecord;
import com.library.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 管理员主界面
 * 提供图书库管理、全局借阅监控、用户管理等功能
 */
public class AdminMainFrame extends JFrame {
    
    private User currentUser;
    private BookDAO bookDAO;
    private BorrowRecordDAO borrowRecordDAO;
    private UserDAO userDAO;
    private BookCategoryDAO categoryDAO;
    
    private JTabbedPane tabbedPane;
    
    // 图书管理相关组件
    private JTextField txtBookTitle;
    private JTable bookTable;
    private DefaultTableModel bookTableModel;
    
    // 用户管理相关组件
    private JTextField txtUserSearch;
    private JTable userTable;
    private DefaultTableModel userTableModel;
    
    // 借阅监控相关组件
    private JTable borrowTable;
    private DefaultTableModel borrowTableModel;
    
    public AdminMainFrame(User user) {
        this.currentUser = user;
        this.bookDAO = new BookDAO();
        this.borrowRecordDAO = new BorrowRecordDAO();
        this.userDAO = new UserDAO();
        this.categoryDAO = new BookCategoryDAO();
        initUI();
    }
    
    /**
     * 初始化界面
     */
    private void initUI() {
        setTitle("图书管理系统 - 管理员中心");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("系统");
        JMenuItem logoutItem = new JMenuItem("安全退出");
        logoutItem.addActionListener(e -> logout());
        menu.add(logoutItem);
        menuBar.add(menu);
        setJMenuBar(menuBar);
        
        // 创建标签页
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("图书管理", createBookManagementPanel());
        tabbedPane.addTab("借阅监控", createBorrowMonitorPanel());
        tabbedPane.addTab("用户管理", createUserManagementPanel());
        add(tabbedPane);
    }
    
    /**
     * 创建图书管理面板
     */
    private JPanel createBookManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 搜索条件面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("搜索条件"));
        
        searchPanel.add(new JLabel("书名:"));
        txtBookTitle = new JTextField(20);
        searchPanel.add(txtBookTitle);
        
        JButton btnSearch = new JButton("搜索");
        btnSearch.addActionListener(e -> searchBooks());
        searchPanel.add(btnSearch);
        
        panel.add(searchPanel, BorderLayout.NORTH);
        
        // 图书列表
        String[] columns = {"ID", "ISBN", "书名", "作者", "出版社", "分类", "价格", "可借/总量", "位置"};
        bookTableModel = new DefaultTableModel(columns, 0);
        bookTable = new JTable(bookTableModel);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        bookTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        bookTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        bookTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        bookTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        bookTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        bookTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        bookTable.getColumnModel().getColumn(6).setPreferredWidth(60);
        bookTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        bookTable.getColumnModel().getColumn(8).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(bookTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 操作按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAdd = new JButton("新增图书");
        btnAdd.addActionListener(e -> showBookEditDialog(null));
        buttonPanel.add(btnAdd);
        
        JButton btnEdit = new JButton("编辑图书");
        btnEdit.addActionListener(e -> editBook());
        buttonPanel.add(btnEdit);
        
        JButton btnDelete = new JButton("删除图书");
        btnDelete.addActionListener(e -> deleteBook());
        buttonPanel.add(btnDelete);
        
        JButton btnRefresh = new JButton("刷新");
        btnRefresh.addActionListener(e -> searchBooks());
        buttonPanel.add(btnRefresh);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 初始加载所有图书
        searchBooks();
        
        return panel;
    }
    
    /**
     * 创建借阅监控面板
     */
    private JPanel createBorrowMonitorPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 借阅记录列表
        String[] columns = {"ID", "用户名", "真实姓名", "图书名称", "借阅时间", "应还时间", "归还时间", "状态", "罚款"};
        borrowTableModel = new DefaultTableModel(columns, 0);
        borrowTable = new JTable(borrowTableModel);
        borrowTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        borrowTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        borrowTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        borrowTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        borrowTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        borrowTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        borrowTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        borrowTable.getColumnModel().getColumn(6).setPreferredWidth(120);
        borrowTable.getColumnModel().getColumn(7).setPreferredWidth(60);
        borrowTable.getColumnModel().getColumn(8).setPreferredWidth(60);
        
        // 逾期高亮渲染
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = (String) table.getValueAt(row, 7);
                if ("逾期".equals(status) && !isSelected) {
                    c.setBackground(Color.RED);
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(table.getBackground());
                    c.setForeground(table.getForeground());
                }
                return c;
            }
        };
        borrowTable.setDefaultRenderer(Object.class, renderer);
        
        JScrollPane scrollPane = new JScrollPane(borrowTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 操作按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = new JButton("刷新");
        btnRefresh.addActionListener(e -> loadBorrowRecords());
        buttonPanel.add(btnRefresh);
        
        JButton btnForceReturn = new JButton("强制归还");
        btnForceReturn.addActionListener(e -> forceReturnBook());
        buttonPanel.add(btnForceReturn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 初始加载借阅记录
        loadBorrowRecords();
        
        return panel;
    }
    
    /**
     * 创建用户管理面板
     */
    private JPanel createUserManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 搜索条件面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("搜索条件"));
        
        searchPanel.add(new JLabel("用户名/姓名:"));
        txtUserSearch = new JTextField(20);
        searchPanel.add(txtUserSearch);
        
        JButton btnSearch = new JButton("搜索");
        btnSearch.addActionListener(e -> searchUsers());
        searchPanel.add(btnSearch);
        
        panel.add(searchPanel, BorderLayout.NORTH);
        
        // 用户列表
        String[] columns = {"ID", "用户名", "真实姓名", "邮箱", "手机号", "状态", "创建时间"};
        userTableModel = new DefaultTableModel(columns, 0);
        userTable = new JTable(userTableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        userTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        userTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        userTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        userTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        userTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        userTable.getColumnModel().getColumn(5).setPreferredWidth(60);
        userTable.getColumnModel().getColumn(6).setPreferredWidth(120);
        
        // 状态颜色渲染
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (column == 5) {
                    String status = (String) value;
                    if ("已禁用".equals(status) && !isSelected) {
                        c.setForeground(Color.RED);
                    } else {
                        c.setForeground(Color.GREEN);
                    }
                }
                return c;
            }
        };
        userTable.setDefaultRenderer(Object.class, renderer);
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 操作按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAdd = new JButton("新增用户");
        btnAdd.addActionListener(e -> showUserEditDialog(null));
        buttonPanel.add(btnAdd);
        
        JButton btnEdit = new JButton("编辑用户");
        btnEdit.addActionListener(e -> editUser());
        buttonPanel.add(btnEdit);
        
        JButton btnToggleStatus = new JButton("启用/禁用");
        btnToggleStatus.addActionListener(e -> toggleUserStatus());
        buttonPanel.add(btnToggleStatus);
        
        JButton btnRefresh = new JButton("刷新");
        btnRefresh.addActionListener(e -> searchUsers());
        buttonPanel.add(btnRefresh);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 初始加载所有用户
        searchUsers();
        
        return panel;
    }
    
    // ==================== 图书管理方法 ====================
    
    /**
     * 搜索图书
     */
    private void searchBooks() {
        String title = txtBookTitle.getText().trim();
        List<Book> books = bookDAO.searchBooks(title, null, null);
        bookTableModel.setRowCount(0);
        
        for (Book book : books) {
            Object[] row = {
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublisher(),
                book.getCategoryName(),
                book.getPrice(),
                book.getAvailableCount() + "/" + book.getTotalCount(),
                book.getLocation()
            };
            bookTableModel.addRow(row);
        }
    }
    
    /**
     * 显示图书编辑对话框
     */
    private void showBookEditDialog(Book book) {
        JDialog dialog = new JDialog(this, book == null ? "新增图书" : "编辑图书", true);
        dialog.setSize(400, 450);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(11, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField txtIsbn = new JTextField();
        JTextField txtTitle = new JTextField();
        JTextField txtAuthor = new JTextField();
        JTextField txtPublisher = new JTextField();
        JTextField txtPublishDate = new JTextField();
        JComboBox<String> cbCategory = new JComboBox<>();
        JTextField txtPrice = new JTextField();
        JTextField txtTotalCount = new JTextField();
        JTextField txtLocation = new JTextField();
        JTextArea txtDescription = new JTextArea(3, 20);
        
        // 填充分类列表
        cbCategory.addItem("请选择分类");
        List<BookCategory> categories = categoryDAO.findAll();
        for (BookCategory cat : categories) {
            cbCategory.addItem(cat.getName());
        }
        
        // 如果是编辑模式，填充数据
        if (book != null) {
            txtIsbn.setText(book.getIsbn());
            txtTitle.setText(book.getTitle());
            txtAuthor.setText(book.getAuthor());
            txtPublisher.setText(book.getPublisher());
            txtPublishDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(book.getPublishDate()));
            cbCategory.setSelectedItem(book.getCategoryName());
            txtPrice.setText(book.getPrice().toString());
            txtTotalCount.setText(String.valueOf(book.getTotalCount()));
            txtLocation.setText(book.getLocation());
            txtDescription.setText(book.getDescription());
        }
        
        panel.add(new JLabel("ISBN:"));
        panel.add(txtIsbn);
        panel.add(new JLabel("书名:"));
        panel.add(txtTitle);
        panel.add(new JLabel("作者:"));
        panel.add(txtAuthor);
        panel.add(new JLabel("出版社:"));
        panel.add(txtPublisher);
        panel.add(new JLabel("出版日期(yyyy-MM-dd):"));
        panel.add(txtPublishDate);
        panel.add(new JLabel("分类:"));
        panel.add(cbCategory);
        panel.add(new JLabel("价格:"));
        panel.add(txtPrice);
        panel.add(new JLabel("总数量:"));
        panel.add(txtTotalCount);
        panel.add(new JLabel("馆藏位置:"));
        panel.add(txtLocation);
        panel.add(new JLabel("简介:"));
        panel.add(new JScrollPane(txtDescription));
        
        JButton btnSave = new JButton("保存");
        btnSave.addActionListener(e -> {
            try {
                Book newBook = new Book();
                if (book != null) {
                    newBook.setId(book.getId());
                }
                newBook.setIsbn(txtIsbn.getText().trim());
                newBook.setTitle(txtTitle.getText().trim());
                newBook.setAuthor(txtAuthor.getText().trim());
                newBook.setPublisher(txtPublisher.getText().trim());
                
                if (!txtPublishDate.getText().isEmpty()) {
                    newBook.setPublishDate(new SimpleDateFormat("yyyy-MM-dd").parse(txtPublishDate.getText()));
                }
                
                String categoryName = (String) cbCategory.getSelectedItem();
                if (!"请选择分类".equals(categoryName)) {
                    BookCategory cat = categoryDAO.findByName(categoryName);
                    newBook.setCategoryId(cat.getId());
                }
                
                newBook.setPrice(new BigDecimal(txtPrice.getText().trim()));
                newBook.setTotalCount(Integer.parseInt(txtTotalCount.getText().trim()));
                newBook.setAvailableCount(book != null ? book.getAvailableCount() : Integer.parseInt(txtTotalCount.getText().trim()));
                newBook.setLocation(txtLocation.getText().trim());
                newBook.setDescription(txtDescription.getText().trim());
                
                if (book == null) {
                    bookDAO.insert(newBook);
                } else {
                    bookDAO.update(newBook);
                }
                
                dialog.dispose();
                searchBooks();
                JOptionPane.showMessageDialog(null, "保存成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "保存失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JButton btnCancel = new JButton("取消");
        btnCancel.addActionListener(e -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    /**
     * 编辑图书
     */
    private void editBook() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(null, "请先选择要编辑的图书", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (Integer) bookTableModel.getValueAt(selectedRow, 0);
        Book book = bookDAO.findById(id);
        if (book != null) {
            showBookEditDialog(book);
        }
    }
    
    /**
     * 删除图书
     */
    private void deleteBook() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(null, "请先选择要删除的图书", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (Integer) bookTableModel.getValueAt(selectedRow, 0);
        
        // 检查是否有未归还的借阅记录
        if (borrowRecordDAO.hasBorrowedRecords(id)) {
            JOptionPane.showMessageDialog(null, "该图书存在未归还的借阅记录，无法删除", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(null, "确定要删除该图书吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            bookDAO.delete(id);
            searchBooks();
            JOptionPane.showMessageDialog(null, "删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // ==================== 用户管理方法 ====================
    
    /**
     * 搜索用户
     */
    private void searchUsers() {
        String keyword = txtUserSearch.getText().trim();
        List<User> users = keyword.isEmpty() ? userDAO.findAllReaders() : userDAO.searchUsers(keyword);
        userTableModel.setRowCount(0);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        for (User user : users) {
            Object[] row = {
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getEmail() != null ? user.getEmail() : "-",
                user.getPhone() != null ? user.getPhone() : "-",
                user.isEnabled() ? "已启用" : "已禁用",
                sdf.format(user.getCreateTime())
            };
            userTableModel.addRow(row);
        }
    }
    
    /**
     * 显示用户编辑对话框
     */
    private void showUserEditDialog(User user) {
        JDialog dialog = new JDialog(this, user == null ? "新增用户" : "编辑用户", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField txtUsername = new JTextField();
        JTextField txtPassword = new JTextField();
        txtPassword.setToolTipText("新增用户时设置密码，编辑时为空则不修改");
        JTextField txtName = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtPhone = new JTextField();
        
        // 如果是编辑模式，填充数据
        if (user != null) {
            txtUsername.setText(user.getUsername());
            txtUsername.setEnabled(false);
            txtName.setText(user.getName());
            txtEmail.setText(user.getEmail());
            txtPhone.setText(user.getPhone());
        }
        
        panel.add(new JLabel("用户名:"));
        panel.add(txtUsername);
        panel.add(new JLabel("密码:"));
        panel.add(txtPassword);
        panel.add(new JLabel("真实姓名:"));
        panel.add(txtName);
        panel.add(new JLabel("邮箱:"));
        panel.add(txtEmail);
        panel.add(new JLabel("手机号:"));
        panel.add(txtPhone);
        
        JButton btnSave = new JButton("保存");
        btnSave.addActionListener(e -> {
            try {
                User newUser = new User();
                if (user != null) {
                    newUser.setId(user.getId());
                    newUser.setUsername(user.getUsername());
                    newUser.setPassword(user.getPassword());
                    newUser.setRole(user.getRole());
                    newUser.setStatus(user.getStatus());
                } else {
                    // 新增用户验证
                    if (txtUsername.getText().isEmpty() || txtPassword.getText().isEmpty()) {
                        JOptionPane.showMessageDialog(null, "用户名和密码不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    if (userDAO.findByUsername(txtUsername.getText().trim()) != null) {
                        JOptionPane.showMessageDialog(null, "用户名已存在", "提示", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    newUser.setUsername(txtUsername.getText().trim());
                    newUser.setPassword(md5Encrypt(txtPassword.getText().trim()));
                    newUser.setRole(User.ROLE_READER);
                    newUser.setStatus(User.STATUS_ENABLED);
                }
                
                // 更新密码（如果输入了新密码）
                if (!txtPassword.getText().isEmpty()) {
                    newUser.setPassword(md5Encrypt(txtPassword.getText().trim()));
                }
                
                newUser.setName(txtName.getText().trim());
                newUser.setEmail(txtEmail.getText().trim());
                newUser.setPhone(txtPhone.getText().trim());
                
                if (user == null) {
                    userDAO.insert(newUser);
                } else {
                    userDAO.update(newUser);
                }
                
                dialog.dispose();
                searchUsers();
                JOptionPane.showMessageDialog(null, "保存成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "保存失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JButton btnCancel = new JButton("取消");
        btnCancel.addActionListener(e -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    /**
     * 编辑用户
     */
    private void editUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(null, "请先选择要编辑的用户", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (Integer) userTableModel.getValueAt(selectedRow, 0);
        User user = userDAO.findById(id);
        if (user != null) {
            showUserEditDialog(user);
        }
    }
    
    /**
     * 切换用户状态
     */
    private void toggleUserStatus() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(null, "请先选择要操作的用户", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (Integer) userTableModel.getValueAt(selectedRow, 0);
        String status = (String) userTableModel.getValueAt(selectedRow, 5);
        
        User user = userDAO.findById(id);
        if (user != null) {
            user.setStatus(user.isEnabled() ? User.STATUS_DISABLED : User.STATUS_ENABLED);
            userDAO.update(user);
            searchUsers();
            JOptionPane.showMessageDialog(null, "状态已更新", "成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // ==================== 借阅监控方法 ====================
    
    /**
     * 加载借阅记录
     */
    private void loadBorrowRecords() {
        borrowRecordDAO.updateOverdueStatus();
        List<BorrowRecord> records = borrowRecordDAO.findAll();
        borrowTableModel.setRowCount(0);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        for (BorrowRecord record : records) {
            Object[] row = {
                record.getId(),
                record.getUsername(),
                record.getUserName(),
                record.getBookTitle(),
                record.getBorrowTime() != null ? sdf.format(record.getBorrowTime()) : "-",
                record.getDueTime() != null ? sdf.format(record.getDueTime()) : "-",
                record.getReturnTime() != null ? sdf.format(record.getReturnTime()) : "-",
                record.getStatusText(),
                record.getFineAmount() != null ? record.getFineAmount() : "0.00"
            };
            borrowTableModel.addRow(row);
        }
    }
    
    /**
     * 强制归还图书
     */
    private void forceReturnBook() {
        int selectedRow = borrowTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(null, "请先选择要强制归还的借阅记录", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (Integer) borrowTableModel.getValueAt(selectedRow, 0);
        String status = (String) borrowTableModel.getValueAt(selectedRow, 7);
        
        if ("已归还".equals(status)) {
            JOptionPane.showMessageDialog(null, "该图书已归还", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        BorrowRecord record = borrowRecordDAO.findById(id);
        if (record != null) {
            record.setReturnTime(new Date());
            record.setStatus(BorrowRecord.STATUS_RETURNED);
            
            // 计算逾期罚款
            if (record.isOverdue()) {
                long days = (new Date().getTime() - record.getDueTime().getTime()) / (1000 * 60 * 60 * 24);
                double fine = days * 0.5;
                record.setFineAmount(BigDecimal.valueOf(fine));
            }
            
            borrowRecordDAO.update(record);
            bookDAO.increaseAvailableCount(record.getBookId(), 1);
            loadBorrowRecords();
            JOptionPane.showMessageDialog(null, "强制归还成功", "成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // ==================== 通用方法 ====================
    
    /**
     * MD5加密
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
        } catch (Exception e) {
            return str;
        }
    }
    
    /**
     * 安全退出
     */
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(null, "确定要退出登录吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
