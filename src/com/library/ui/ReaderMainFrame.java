package com.library.ui;

import com.library.dao.BookCategoryDAO;
import com.library.dao.BookDAO;
import com.library.dao.BorrowRecordDAO;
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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 普通用户（读者）主界面
 * 提供图书检索、借阅、归还等功能
 */
public class ReaderMainFrame extends JFrame {
    
    private User currentUser;
    private BookDAO bookDAO;
    private BorrowRecordDAO borrowRecordDAO;
    private BookCategoryDAO categoryDAO;
    
    private JTabbedPane tabbedPane;
    
    // 图书检索相关组件
    private JTextField txtTitle;
    private JTextField txtAuthor;
    private JComboBox<String> cbCategory;
    private JTable bookTable;
    private DefaultTableModel bookTableModel;
    
    // 借阅记录相关组件
    private JTable borrowTable;
    private DefaultTableModel borrowTableModel;
    
    public ReaderMainFrame(User user) {
        this.currentUser = user;
        this.bookDAO = new BookDAO();
        this.borrowRecordDAO = new BorrowRecordDAO();
        this.categoryDAO = new BookCategoryDAO();
        initUI();
    }
    
    /**
     * 初始化界面
     */
    private void initUI() {
        setTitle("图书管理系统 - 读者中心");
        setSize(900, 600);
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
        tabbedPane.addTab("图书检索", createBookSearchPanel());
        tabbedPane.addTab("我的借阅", createBorrowPanel());
        add(tabbedPane);
    }
    
    /**
     * 创建图书检索面板
     */
    private JPanel createBookSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 搜索条件面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("搜索条件"));
        
        searchPanel.add(new JLabel("书名:"));
        txtTitle = new JTextField(15);
        searchPanel.add(txtTitle);
        
        searchPanel.add(new JLabel("作者:"));
        txtAuthor = new JTextField(15);
        searchPanel.add(txtAuthor);
        
        searchPanel.add(new JLabel("分类:"));
        cbCategory = new JComboBox<>();
        cbCategory.addItem("全部");
        List<BookCategory> categories = categoryDAO.findAll();
        for (BookCategory cat : categories) {
            cbCategory.addItem(cat.getName());
        }
        searchPanel.add(cbCategory);
        
        JButton btnSearch = new JButton("搜索");
        btnSearch.addActionListener(e -> searchBooks());
        searchPanel.add(btnSearch);
        
        panel.add(searchPanel, BorderLayout.NORTH);
        
        // 图书列表
        String[] columns = {"ISBN", "书名", "作者", "出版社", "分类", "价格", "库存", "馆藏位置"};
        bookTableModel = new DefaultTableModel(columns, 0);
        bookTable = new JTable(bookTableModel);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        bookTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        bookTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        bookTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        bookTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        bookTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        bookTable.getColumnModel().getColumn(5).setPreferredWidth(60);
        bookTable.getColumnModel().getColumn(6).setPreferredWidth(60);
        bookTable.getColumnModel().getColumn(7).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(bookTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 操作按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnBorrow = new JButton("借阅");
        btnBorrow.addActionListener(e -> borrowBook());
        buttonPanel.add(btnBorrow);
        
        JButton btnDetail = new JButton("查看详情");
        btnDetail.addActionListener(e -> showBookDetail());
        buttonPanel.add(btnDetail);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 初始加载所有图书
        searchBooks();
        
        return panel;
    }
    
    /**
     * 创建我的借阅面板
     */
    private JPanel createBorrowPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 借阅记录列表
        String[] columns = {"图书名称", "借阅时间", "应还时间", "实际归还", "状态", "罚款金额"};
        borrowTableModel = new DefaultTableModel(columns, 0);
        borrowTable = new JTable(borrowTableModel);
        borrowTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 设置表格样式
        borrowTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        borrowTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        borrowTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        borrowTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        borrowTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        borrowTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        
        // 逾期高亮渲染
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = (String) table.getValueAt(row, 4);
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
        
        JButton btnReturn = new JButton("归还图书");
        btnReturn.addActionListener(e -> returnBook());
        buttonPanel.add(btnReturn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 初始加载借阅记录
        loadBorrowRecords();
        
        return panel;
    }
    
    /**
     * 搜索图书
     */
    private void searchBooks() {
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String categoryName = (String) cbCategory.getSelectedItem();
        
        // 获取分类ID
        Integer categoryId = null;
        if (!"全部".equals(categoryName)) {
            BookCategory category = categoryDAO.findByName(categoryName);
            if (category != null) {
                categoryId = category.getId();
            }
        }
        
        List<Book> books = bookDAO.searchBooks(title, author, categoryId);
        bookTableModel.setRowCount(0);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        for (Book book : books) {
            Object[] row = {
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
     * 加载借阅记录
     */
    private void loadBorrowRecords() {
        // 更新逾期状态
        borrowRecordDAO.updateOverdueStatus();
        
        List<BorrowRecord> records = borrowRecordDAO.findByUserId(currentUser.getId());
        borrowTableModel.setRowCount(0);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        for (BorrowRecord record : records) {
            Object[] row = {
                record.getBookTitle(),
                record.getBorrowTime() != null ? sdf.format(record.getBorrowTime()) : "",
                record.getDueTime() != null ? sdf.format(record.getDueTime()) : "",
                record.getReturnTime() != null ? sdf.format(record.getReturnTime()) : "-",
                record.getStatusText(),
                record.getFineAmount() != null ? record.getFineAmount() : "0.00"
            };
            borrowTableModel.addRow(row);
        }
    }
    
    /**
     * 借阅图书
     */
    private void borrowBook() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(null, "请先选择要借阅的图书", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String isbn = (String) bookTableModel.getValueAt(selectedRow, 0);
        Book book = bookDAO.findByIsbn(isbn);
        
        if (book == null) {
            JOptionPane.showMessageDialog(null, "图书不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!book.isAvailable()) {
            JOptionPane.showMessageDialog(null, "该图书已全部借出，暂时无法借阅", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 检查用户是否已借阅该图书
        if (borrowRecordDAO.isBorrowed(currentUser.getId(), book.getId())) {
            JOptionPane.showMessageDialog(null, "您已借阅过该图书，尚未归还", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 创建借阅记录
        BorrowRecord record = new BorrowRecord();
        record.setUserId(currentUser.getId());
        record.setBookId(book.getId());
        record.setBorrowTime(new Date());
        // 默认借阅30天
        Date dueTime = new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000);
        record.setDueTime(dueTime);
        record.setStatus(BorrowRecord.STATUS_BORROWED);
        
        // 更新图书库存
        bookDAO.decreaseAvailableCount(book.getId(), 1);
        
        // 添加借阅记录
        borrowRecordDAO.insert(record);
        
        JOptionPane.showMessageDialog(null, "借阅成功！应还时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(dueTime), "成功", JOptionPane.INFORMATION_MESSAGE);
        
        // 刷新列表
        searchBooks();
        loadBorrowRecords();
    }
    
    /**
     * 归还图书
     */
    private void returnBook() {
        int selectedRow = borrowTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(null, "请先选择要归还的图书", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String bookTitle = (String) borrowTableModel.getValueAt(selectedRow, 0);
        String status = (String) borrowTableModel.getValueAt(selectedRow, 4);
        
        if ("已归还".equals(status)) {
            JOptionPane.showMessageDialog(null, "该图书已归还", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 获取借阅记录
        List<BorrowRecord> records = borrowRecordDAO.findByUserId(currentUser.getId());
        BorrowRecord targetRecord = null;
        for (BorrowRecord record : records) {
            if (bookTitle.equals(record.getBookTitle()) && !record.isReturned()) {
                targetRecord = record;
                break;
            }
        }
        
        if (targetRecord == null) {
            JOptionPane.showMessageDialog(null, "未找到借阅记录", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 更新记录状态
        targetRecord.setReturnTime(new Date());
        targetRecord.setStatus(BorrowRecord.STATUS_RETURNED);
        
        // 计算逾期罚款（每天0.5元）
        if (targetRecord.isOverdue()) {
            long days = (new Date().getTime() - targetRecord.getDueTime().getTime()) / (1000 * 60 * 60 * 24);
            double fine = days * 0.5;
            targetRecord.setFineAmount(java.math.BigDecimal.valueOf(fine));
        }
        
        // 更新数据库
        borrowRecordDAO.update(targetRecord);
        bookDAO.increaseAvailableCount(targetRecord.getBookId(), 1);
        
        JOptionPane.showMessageDialog(null, "归还成功！" + 
            (targetRecord.getFineAmount().doubleValue() > 0 ? "逾期罚款：" + targetRecord.getFineAmount() + "元" : ""), 
            "成功", JOptionPane.INFORMATION_MESSAGE);
        
        // 刷新列表
        searchBooks();
        loadBorrowRecords();
    }
    
    /**
     * 查看图书详情
     */
    private void showBookDetail() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(null, "请先选择要查看的图书", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String isbn = (String) bookTableModel.getValueAt(selectedRow, 0);
        Book book = bookDAO.findByIsbn(isbn);
        
        if (book == null) {
            JOptionPane.showMessageDialog(null, "图书不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        StringBuilder detail = new StringBuilder();
        detail.append("书名：").append(book.getTitle()).append("\n");
        detail.append("ISBN：").append(book.getIsbn()).append("\n");
        detail.append("作者：").append(book.getAuthor()).append("\n");
        detail.append("出版社：").append(book.getPublisher()).append("\n");
        detail.append("出版日期：").append(book.getPublishDate() != null ? sdf.format(book.getPublishDate()) : "-").append("\n");
        detail.append("分类：").append(book.getCategoryName()).append("\n");
        detail.append("定价：").append(book.getPrice()).append("\n");
        detail.append("馆藏位置：").append(book.getLocation()).append("\n");
        detail.append("库存：").append(book.getAvailableCount()).append("/").append(book.getTotalCount()).append("\n");
        detail.append("简介：").append(book.getDescription() != null ? book.getDescription() : "-");
        
        JOptionPane.showMessageDialog(null, detail.toString(), "图书详情", JOptionPane.INFORMATION_MESSAGE);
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
