package com.library.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 借阅记录实体类
 * 对应数据库borrow_record表
 */
public class BorrowRecord {
    
    /** 记录ID */
    private Integer id;
    
    /** 借阅用户ID */
    private Integer userId;
    
    /** 用户名 */
    private String username;
    
    /** 用户真实姓名 */
    private String userName;
    
    /** 借阅图书ID */
    private Integer bookId;
    
    /** 图书名称 */
    private String bookTitle;
    
    /** 借阅时间 */
    private Date borrowTime;
    
    /** 应还时间 */
    private Date dueTime;
    
    /** 实际归还时间 */
    private Date returnTime;
    
    /** 状态：1-借阅中，2-已归还，3-逾期 */
    private Integer status;
    
    /** 逾期罚款金额 */
    private BigDecimal fineAmount;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 状态常量定义 */
    public static final int STATUS_BORROWED = 1;
    public static final int STATUS_RETURNED = 2;
    public static final int STATUS_OVERDUE = 3;
    
    // 空构造函数
    public BorrowRecord() {}
    
    // Getters and Setters
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public Integer getBookId() {
        return bookId;
    }
    
    public void setBookId(Integer bookId) {
        this.bookId = bookId;
    }
    
    public String getBookTitle() {
        return bookTitle;
    }
    
    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }
    
    public Date getBorrowTime() {
        return borrowTime;
    }
    
    public void setBorrowTime(Date borrowTime) {
        this.borrowTime = borrowTime;
    }
    
    public Date getDueTime() {
        return dueTime;
    }
    
    public void setDueTime(Date dueTime) {
        this.dueTime = dueTime;
    }
    
    public Date getReturnTime() {
        return returnTime;
    }
    
    public void setReturnTime(Date returnTime) {
        this.returnTime = returnTime;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public BigDecimal getFineAmount() {
        return fineAmount;
    }
    
    public void setFineAmount(BigDecimal fineAmount) {
        this.fineAmount = fineAmount;
    }
    
    public Date getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    
    /**
     * 判断是否逾期
     * @return true-逾期，false-未逾期
     */
    public boolean isOverdue() {
        return STATUS_OVERDUE == this.status;
    }
    
    /**
     * 判断是否在借阅中
     * @return true-借阅中，false-已归还或逾期
     */
    public boolean isBorrowed() {
        return STATUS_BORROWED == this.status;
    }
    
    /**
     * 判断是否已归还
     * @return true-已归还，false-未归还
     */
    public boolean isReturned() {
        return STATUS_RETURNED == this.status;
    }
    
    /**
     * 获取状态描述
     * @return 状态字符串
     */
    public String getStatusText() {
        switch (status) {
            case STATUS_BORROWED:
                return "借阅中";
            case STATUS_RETURNED:
                return "已归还";
            case STATUS_OVERDUE:
                return "逾期";
            default:
                return "未知";
        }
    }
    
    @Override
    public String toString() {
        return "BorrowRecord{" +
                "id=" + id +
                ", userId=" + userId +
                ", bookId=" + bookId +
                ", status=" + status +
                '}';
    }
}
