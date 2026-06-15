package com.library.dao;

import com.library.model.Book;
import com.library.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书数据访问对象
 * 提供图书表的CRUD操作
 */
public class BookDAO {
    
    /**
     * 根据图书ID查询图书
     * @param id 图书ID
     * @return Book对象，不存在返回null
     */
    public Book findById(Integer id) {
        String sql = "SELECT b.*, c.name as category_name FROM book b LEFT JOIN book_category c ON b.category_id = c.id WHERE b.id = ?";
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
     * 根据ISBN查询图书
     * @param isbn ISBN编号
     * @return Book对象，不存在返回null
     */
    public Book findByIsbn(String isbn) {
        String sql = "SELECT b.*, c.name as category_name FROM book b LEFT JOIN book_category c ON b.category_id = c.id WHERE b.isbn = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, isbn);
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
     * 查询所有图书
     * @return 图书列表
     */
    public List<Book> findAll() {
        String sql = "SELECT b.*, c.name as category_name FROM book b LEFT JOIN book_category c ON b.category_id = c.id ORDER BY b.create_time DESC";
        return executeQuery(sql);
    }
    
    /**
     * 根据条件搜索图书
     * @param title 书名关键词
     * @param author 作者关键词
     * @param categoryId 分类ID（可选）
     * @return 图书列表
     */
    public List<Book> searchBooks(String title, String author, Integer categoryId) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT b.*, c.name as category_name FROM book b LEFT JOIN book_category c ON b.category_id = c.id WHERE 1=1");
        
        List<Object> params = new ArrayList<>();
        
        if (title != null && !title.trim().isEmpty()) {
            sql.append(" AND b.title LIKE ?");
            params.add("%" + title.trim() + "%");
        }
        
        if (author != null && !author.trim().isEmpty()) {
            sql.append(" AND b.author LIKE ?");
            params.add("%" + author.trim() + "%");
        }
        
        if (categoryId != null && categoryId > 0) {
            sql.append(" AND b.category_id = ?");
            params.add(categoryId);
        }
        
        sql.append(" ORDER BY b.create_time DESC");
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql.toString());
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                books.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, stmt, conn);
        }
        return books;
    }
    
    /**
     * 添加图书
     * @param book 图书对象
     * @return 影响的行数
     */
    public int insert(Book book) {
        String sql = "INSERT INTO book (isbn, title, author, publisher, publish_date, category_id, price, total_count, available_count, location, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getPublisher());
            stmt.setDate(5, book.getPublishDate() != null ? new java.sql.Date(book.getPublishDate().getTime()) : null);
            stmt.setInt(6, book.getCategoryId() != null ? book.getCategoryId() : 0);
            stmt.setBigDecimal(7, book.getPrice());
            stmt.setInt(8, book.getTotalCount());
            stmt.setInt(9, book.getAvailableCount());
            stmt.setString(10, book.getLocation());
            stmt.setString(11, book.getDescription());
            
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(stmt, conn);
        }
        return 0;
    }
    
    /**
     * 更新图书信息
     * @param book 图书对象
     * @return 影响的行数
     */
    public int update(Book book) {
        String sql = "UPDATE book SET isbn = ?, title = ?, author = ?, publisher = ?, publish_date = ?, category_id = ?, price = ?, total_count = ?, available_count = ?, location = ?, description = ?, update_time = CURRENT_TIMESTAMP WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getPublisher());
            stmt.setDate(5, book.getPublishDate() != null ? new java.sql.Date(book.getPublishDate().getTime()) : null);
            stmt.setInt(6, book.getCategoryId() != null ? book.getCategoryId() : 0);
            stmt.setBigDecimal(7, book.getPrice());
            stmt.setInt(8, book.getTotalCount());
            stmt.setInt(9, book.getAvailableCount());
            stmt.setString(10, book.getLocation());
            stmt.setString(11, book.getDescription());
            stmt.setInt(12, book.getId());
            
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(stmt, conn);
        }
        return 0;
    }
    
    /**
     * 删除图书
     * @param id 图书ID
     * @return 影响的行数
     */
    public int delete(Integer id) {
        String sql = "DELETE FROM book WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(stmt, conn);
        }
        return 0;
    }
    
    /**
     * 减少图书可借数量（借阅时调用）
     * @param bookId 图书ID
     * @param count 减少数量
     * @return 影响的行数
     */
    public int decreaseAvailableCount(Integer bookId, int count) {
        String sql = "UPDATE book SET available_count = available_count - ? WHERE id = ? AND available_count >= ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, count);
            stmt.setInt(2, bookId);
            stmt.setInt(3, count);
            
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(stmt, conn);
        }
        return 0;
    }
    
    /**
     * 增加图书可借数量（归还时调用）
     * @param bookId 图书ID
     * @param count 增加数量
     * @return 影响的行数
     */
    public int increaseAvailableCount(Integer bookId, int count) {
        String sql = "UPDATE book SET available_count = available_count + ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, count);
            stmt.setInt(2, bookId);
            
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(stmt, conn);
        }
        return 0;
    }
    
    /**
     * 执行通用查询
     * @param sql SQL语句
     * @return 图书列表
     */
    private List<Book> executeQuery(String sql) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                books.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, stmt, conn);
        }
        return books;
    }
    
    /**
     * 将ResultSet映射为Book对象
     * @param rs ResultSet对象
     * @return Book对象
     * @throws SQLException SQL异常
     */
    private Book mapRow(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setPublisher(rs.getString("publisher"));
        book.setPublishDate(rs.getDate("publish_date"));
        book.setCategoryId(rs.getInt("category_id"));
        book.setCategoryName(rs.getString("category_name"));
        book.setPrice(rs.getBigDecimal("price"));
        book.setTotalCount(rs.getInt("total_count"));
        book.setAvailableCount(rs.getInt("available_count"));
        book.setLocation(rs.getString("location"));
        book.setDescription(rs.getString("description"));
        book.setCreateTime(rs.getTimestamp("create_time"));
        book.setUpdateTime(rs.getTimestamp("update_time"));
        return book;
    }
}
