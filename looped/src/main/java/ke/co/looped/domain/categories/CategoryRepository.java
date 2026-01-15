package ke.co.looped.domain.categories;

import ke.co.looped.config.DatabaseConfig;
import ke.co.looped.util.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Category Repository - Database access layer for categories
 */
public class CategoryRepository {
    private static final Logger logger = Logger.getLogger(CategoryRepository.class);
    
    /**
     * Find all categories
     */
    public List<Category> findAll() {
        String sql = "SELECT c.*, p.name as parent_name FROM categories c " +
                    "LEFT JOIN categories p ON c.parent_id = p.category_id " +
                    "WHERE c.is_active = TRUE " +
                    "ORDER BY c.display_order, c.name";
        
        List<Category> categories = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to find all categories", e);
        }
        
        return categories;
    }
    
    /**
     * Find root categories (no parent)
     */
    public List<Category> findRootCategories() {
        String sql = "SELECT * FROM categories " +
                    "WHERE parent_id IS NULL AND is_active = TRUE " +
                    "ORDER BY display_order, name";
        
        List<Category> categories = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to find root categories", e);
        }
        
        return categories;
    }
    
    /**
     * Find subcategories by parent ID
     */
    public List<Category> findByParent(int parentId) {
        String sql = "SELECT c.*, p.name as parent_name FROM categories c " +
                    "LEFT JOIN categories p ON c.parent_id = p.category_id " +
                    "WHERE c.parent_id = ? AND c.is_active = TRUE " +
                    "ORDER BY c.display_order, c.name";
        
        List<Category> categories = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, parentId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to find categories by parent", e);
        }
        
        return categories;
    }
    
    /**
     * Find category by ID
     */
    public Category findById(int categoryId) {
        String sql = "SELECT c.*, p.name as parent_name FROM categories c " +
                    "LEFT JOIN categories p ON c.parent_id = p.category_id " +
                    "WHERE c.category_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, categoryId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCategory(rs);
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to find category by ID", e);
            return null;
        }
    }
    
    /**
     * Create new category
     */
    public Category create(Category category) {
        String sql = "INSERT INTO categories (name, description, parent_id, icon_url, display_order) " +
                    "VALUES (?, ?, ?, ?, ?) RETURNING category_id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, category.getName());
            stmt.setString(2, category.getDescription());
            stmt.setObject(3, category.getParentId(), Types.INTEGER);
            stmt.setString(4, category.getIconUrl());
            stmt.setInt(5, category.getDisplayOrder() != null ? category.getDisplayOrder() : 0);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                category.setCategoryId(rs.getInt("category_id"));
                logger.info("Category created: {} (ID: {})", category.getName(), category.getCategoryId());
                return category;
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to create category", e);
            return null;
        }
    }
    
    /**
     * Update category
     */
    public boolean update(Category category) {
        String sql = "UPDATE categories SET name = ?, description = ?, parent_id = ?, " +
                    "icon_url = ?, display_order = ?, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE category_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, category.getName());
            stmt.setString(2, category.getDescription());
            stmt.setObject(3, category.getParentId(), Types.INTEGER);
            stmt.setString(4, category.getIconUrl());
            stmt.setInt(5, category.getDisplayOrder() != null ? category.getDisplayOrder() : 0);
            stmt.setInt(6, category.getCategoryId());
            
            int rows = stmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            logger.error("Failed to update category", e);
            return false;
        }
    }
    
    /**
     * Delete category (soft delete)
     */
    public boolean delete(int categoryId) {
        String sql = "UPDATE categories SET is_active = FALSE, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE category_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, categoryId);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("Category deleted: {}", categoryId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Failed to delete category", e);
            return false;
        }
    }
    
    /**
     * Map ResultSet to Category object
     */
    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setCategoryId(rs.getInt("category_id"));
        category.setName(rs.getString("name"));
        category.setDescription(rs.getString("description"));
        category.setParentId((Integer) rs.getObject("parent_id"));
        category.setParentName(rs.getString("parent_name"));
        category.setIconUrl(rs.getString("icon_url"));
        category.setDisplayOrder(rs.getInt("display_order"));
        category.setIsActive(rs.getBoolean("is_active"));
        category.setCreatedAt(rs.getTimestamp("created_at"));
        category.setUpdatedAt(rs.getTimestamp("updated_at"));
        return category;
    }
}
