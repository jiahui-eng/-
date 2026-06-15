package com.library.dao;

import com.library.model.BorrowRecord;
import com.library.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 借阅记录数据访问对象
 * 提供借阅记录表的CRUD操作
 */
public class BorrowRecordDAO {
    
    /**
     * 根据记录ID查询借阅记录
     * @param id 记录ID
     * @return BorrowRecord对象，不存在返回null
     */
    public BorrowRecord findById(Integer id) {
        String sql = "SELECT br.*, u.username, u.name as user_name, b.title as book_title FROM borrow_record br " +
                     "LEFT JOIN user u ON br.user_id = u.id " +
                     "LEFT JOIN book b ON br.book_id = b.id WHERE br.id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, stmt, conn);
        }
        return null;
    }
    
    /**
     * 根据用户ID查询借阅记录
     * @param userId 用户ID
     * @return 借阅记录列表
     */
    public List<BorrowRecord> findByUserId(Integer userId) {
        String sql = "SELECT br.*, u.username, u.name as user_name, b.title as book_title FROM borrow_record br " +
                     "LEFT JOIN user u ON br.user_id = u.id " +
                     "LEFT JOIN book b ON br.book_id = b.id WHERE br.user_id = ? ORDER BY br.borrow_time DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<BorrowRecord> records = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                records.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, stmt, conn);
        }
        return records;
    }
    
    /**
     * 查询用户未归还的借阅记录
     * @param userId 用户ID
     * @return 借阅记录列表
     */
    public List<BorrowRecord> findUnreturnedByUserId(Integer userId) {
        String sql = "SELECT br.*, u.username, u.name as user_name, b.title as book_title FROM borrow_record br " +
                     "LEFT JOIN user u ON br.user_id = u.id " +
                     "LEFT JOIN book b ON br.book_id = b.id WHERE br.user_id = ? AND br.status IN (1, 3) ORDER BY br.borrow_time DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<BorrowRecord> records = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                records.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, stmt, conn);
        }
        return records;
    }
    
    /**
     * 查询所有借阅记录（管理员用）
     * @return 借阅记录列表
     */
    public List<BorrowRecord> findAll() {
        String sql = "SELECT br.*, u.username, u.name as user_name, b.title as book_title FROM borrow_record br " +
                     "LEFT JOIN user u ON br.user_id = u.id " +
                     "LEFT JOIN book b ON br.book_id = b.id ORDER BY br.borrow_time DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<BorrowRecord> records = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                records.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, stmt, conn);
        }
        return records;
    }
    
    /**
     * 添加借阅记录
     * @param record 借阅记录对象
     * @return 影响的行数
     */
    public int insert(BorrowRecord record) {
        String sql = "INSERT INTO borrow_record (user_id, book_id, borrow_time, due_time, status) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, record.getUserId());
            stmt.setInt(2, record.getBookId());
            stmt.setTimestamp(3, new java.sql.Timestamp(record.getBorrowTime().getTime()));
            stmt.setTimestamp(4, new java.sql.Timestamp(record.getDueTime().getTime()));
            stmt.setInt(5, record.getStatus());
            
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(stmt, conn);
        }
        return 0;
    }
    
    /**
     * 更新借阅记录（归还时调用）
     * @param record 借阅记录对象
     * @return 影响的行数
     */
    public int update(BorrowRecord record) {
        String sql = "UPDATE borrow_record SET return_time = ?, status = ?, fine_amount = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setTimestamp(1, record.getReturnTime() != null ? new java.sql.Timestamp(record.getReturnTime().getTime()) : null);
            stmt.setInt(2, record.getStatus());
            stmt.setBigDecimal(3, record.getFineAmount());
            stmt.setInt(4, record.getId());
            
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(stmt, conn);
        }
        return 0;
    }
    
    /**
     * 更新记录状态（用于逾期处理）
     * @param id 记录ID
     * @param status 状态
     * @return 影响的行数
     */
    public int updateStatus(Integer id, Integer status) {
        String sql = "UPDATE borrow_record SET status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, status);
            stmt.setInt(2, id);
            
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(stmt, conn);
        }
        return 0;
    }
    
    /**
     * 检查用户是否已借阅某本书（未归还）
     * @param userId 用户ID
     * @param bookId 图书ID
     * @return true-已借阅，false-未借阅
     */
    public boolean isBorrowed(Integer userId, Integer bookId) {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE user_id = ? AND book_id = ? AND status IN (1, 3)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setInt(2, bookId);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, stmt, conn);
        }
        return false;
    }
    
    /**
     * 检查某本书是否被借阅（未归还）
     * @param bookId 图书ID
     * @return true-有借阅，false-无借阅
     */
    public boolean hasBorrowedRecords(Integer bookId) {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE book_id = ? AND status IN (1, 3)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, bookId);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, stmt, conn);
        }
        return false;
    }
    
    /**
     * 更新逾期状态
     * 将已到期但未归还的记录标记为逾期
     */
    public void updateOverdueStatus() {
        String sql = "UPDATE borrow_record SET status = 3 WHERE status = 1 AND due_time < ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setTimestamp(1, new java.sql.Timestamp(new Date().getTime()));
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(stmt, conn);
        }
    }
    
    /**
     * 将ResultSet映射为BorrowRecord对象
     * @param rs ResultSet对象
     * @return BorrowRecord对象
     * @throws SQLException SQL异常
     */
    private BorrowRecord mapRow(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setId(rs.getInt("id"));
        record.setUserId(rs.getInt("user_id"));
        record.setUsername(rs.getString("username"));
        record.setUserName(rs.getString("user_name"));
        record.setBookId(rs.getInt("book_id"));
        record.setBookTitle(rs.getString("book_title"));
        record.setBorrowTime(rs.getTimestamp("borrow_time"));
        record.setDueTime(rs.getTimestamp("due_time"));
        record.setReturnTime(rs.getTimestamp("return_time"));
        record.setStatus(rs.getInt("status"));
        record.setFineAmount(rs.getBigDecimal("fine_amount"));
        record.setCreateTime(rs.getTimestamp("create_time"));
        return record;
    }
}
