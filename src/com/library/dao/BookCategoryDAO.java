package com.library.dao;

import com.library.model.BookCategory;
import com.library.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书分类数据访问对象
 * 提供图书分类表的CRUD操作
 */
public class BookCategoryDAO {
    
    /**
     * 根据分类ID查询分类
     * @param id 分类ID
     * @return BookCategory对象，不存在返回null
     */
    public BookCategory findById(Integer id) {
        String sql = "SELECT * FROM book_category WHERE id = ?";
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
     * 根据分类名称查询分类
     * @param name 分类名称
     * @return BookCategory对象，不存在返回null
     */
    public BookCategory findByName(String name) {
        String sql = "SELECT * FROM book_category WHERE name = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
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
     * 查询所有分类
     * @return 分类列表
     */
    public List<BookCategory> findAll() {
        String sql = "SELECT * FROM book_category ORDER BY id ASC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<BookCategory> categories = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                categories.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, stmt, conn);
        }
        return categories;
    }
    
    /**
     * 添加分类
     * @param category 分类对象
     * @return 影响的行数
     */
    public int insert(BookCategory category) {
        String sql = "INSERT INTO book_category (name, description) VALUES (?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, category.getName());
            stmt.setString(2, category.getDescription());
            
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(stmt, conn);
        }
        return 0;
    }
    
    /**
     * 更新分类
     * @param category 分类对象
     * @return 影响的行数
     */
    public int update(BookCategory category) {
        String sql = "UPDATE book_category SET name = ?, description = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, category.getName());
            stmt.setString(2, category.getDescription());
            stmt.setInt(3, category.getId());
            
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(stmt, conn);
        }
        return 0;
    }
    
    /**
     * 删除分类
     * @param id 分类ID
     * @return 影响的行数
     */
    public int delete(Integer id) {
        String sql = "DELETE FROM book_category WHERE id = ?";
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
     * 将ResultSet映射为BookCategory对象
     * @param rs ResultSet对象
     * @return BookCategory对象
     * @throws SQLException SQL异常
     */
    private BookCategory mapRow(ResultSet rs) throws SQLException {
        BookCategory category = new BookCategory();
        category.setId(rs.getInt("id"));
        category.setName(rs.getString("name"));
        category.setDescription(rs.getString("description"));
        category.setCreateTime(rs.getTimestamp("create_time"));
        return category;
    }
}
