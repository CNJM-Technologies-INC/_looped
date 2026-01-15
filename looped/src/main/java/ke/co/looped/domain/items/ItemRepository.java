package ke.co.looped.domain.items;

import ke.co.looped.config.DatabaseConfig;
import ke.co.looped.util.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Item Repository - Database access layer for items
 */
public class ItemRepository {
    private static final Logger logger = Logger.getLogger(ItemRepository.class);
    
    /**
     * Find item by ID
     */
    public Item findById(int itemId) {
        String sql = "SELECT i.*, c.name as category_name, l.name as location_name, " +
                    "u.first_name || ' ' || u.last_name as seller_name, u.email as seller_email, u.rating as seller_rating " +
                    "FROM items i " +
                    "LEFT JOIN categories c ON i.category_id = c.category_id " +
                    "LEFT JOIN locations l ON i.location_id = l.location_id " +
                    "LEFT JOIN users u ON i.seller_id = u.user_id " +
                    "WHERE i.item_id = ? AND i.is_deleted = FALSE";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToItem(rs);
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to find item by ID", e);
            return null;
        }
    }
    
    /**
     * Find all items with pagination
     */
    public List<Item> findAll(int limit, int offset) {
        String sql = "SELECT i.*, c.name as category_name, l.name as location_name, " +
                    "u.first_name || ' ' || u.last_name as seller_name, u.email as seller_email, u.rating as seller_rating " +
                    "FROM items i " +
                    "LEFT JOIN categories c ON i.category_id = c.category_id " +
                    "LEFT JOIN locations l ON i.location_id = l.location_id " +
                    "LEFT JOIN users u ON i.seller_id = u.user_id " +
                    "WHERE i.is_deleted = FALSE AND i.status = 'available' " +
                    "ORDER BY i.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to find all items", e);
        }
        
        return items;
    }
    
    /**
     * Find items by seller
     */
    public List<Item> findBySeller(int sellerId, int limit, int offset) {
        String sql = "SELECT i.*, c.name as category_name, l.name as location_name, " +
                    "u.first_name || ' ' || u.last_name as seller_name, u.email as seller_email, u.rating as seller_rating " +
                    "FROM items i " +
                    "LEFT JOIN categories c ON i.category_id = c.category_id " +
                    "LEFT JOIN locations l ON i.location_id = l.location_id " +
                    "LEFT JOIN users u ON i.seller_id = u.user_id " +
                    "WHERE i.seller_id = ? AND i.is_deleted = FALSE " +
                    "ORDER BY i.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sellerId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to find items by seller", e);
        }
        
        return items;
    }
    
    /**
     * Find items by category
     */
    public List<Item> findByCategory(int categoryId, int limit, int offset) {
        String sql = "SELECT i.*, c.name as category_name, l.name as location_name, " +
                    "u.first_name || ' ' || u.last_name as seller_name, u.email as seller_email, u.rating as seller_rating " +
                    "FROM items i " +
                    "LEFT JOIN categories c ON i.category_id = c.category_id " +
                    "LEFT JOIN locations l ON i.location_id = l.location_id " +
                    "LEFT JOIN users u ON i.seller_id = u.user_id " +
                    "WHERE i.category_id = ? AND i.is_deleted = FALSE AND i.status = 'available' " +
                    "ORDER BY i.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, categoryId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to find items by category", e);
        }
        
        return items;
    }
    
    /**
     * Search items by title or description
     */
    public List<Item> search(String query, int limit, int offset) {
        String sql = "SELECT i.*, c.name as category_name, l.name as location_name, " +
                    "u.first_name || ' ' || u.last_name as seller_name, u.email as seller_email, u.rating as seller_rating " +
                    "FROM items i " +
                    "LEFT JOIN categories c ON i.category_id = c.category_id " +
                    "LEFT JOIN locations l ON i.location_id = l.location_id " +
                    "LEFT JOIN users u ON i.seller_id = u.user_id " +
                    "WHERE (i.title ILIKE ? OR i.description ILIKE ?) " +
                    "AND i.is_deleted = FALSE AND i.status = 'available' " +
                    "ORDER BY i.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Item> items = new ArrayList<>();
        String searchPattern = "%" + query + "%";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setInt(3, limit);
            stmt.setInt(4, offset);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to search items", e);
        }
        
        return items;
    }
    
    /**
     * Create new item
     */
    public Item create(Item item) {
        String sql = "INSERT INTO items (seller_id, category_id, location_id, title, description, " +
                    "price, currency_code, condition, status, is_negotiable) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING item_id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, item.getSellerId());
            stmt.setObject(2, item.getCategoryId(), Types.INTEGER);
            stmt.setObject(3, item.getLocationId(), Types.INTEGER);
            stmt.setString(4, item.getTitle());
            stmt.setString(5, item.getDescription());
            stmt.setBigDecimal(6, item.getPrice());
            stmt.setString(7, item.getCurrencyCode());
            stmt.setString(8, item.getCondition());
            stmt.setString(9, item.getStatus());
            stmt.setBoolean(10, item.getIsNegotiable() != null ? item.getIsNegotiable() : false);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                item.setItemId(rs.getInt("item_id"));
                logger.info("Item created: {} (ID: {})", item.getTitle(), item.getItemId());
                return item;
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to create item", e);
            return null;
        }
    }
    
    /**
     * Update item
     */
    public boolean update(Item item) {
        String sql = "UPDATE items SET category_id = ?, location_id = ?, title = ?, description = ?, " +
                    "price = ?, currency_code = ?, condition = ?, status = ?, is_negotiable = ?, " +
                    "updated_at = CURRENT_TIMESTAMP WHERE item_id = ? AND seller_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setObject(1, item.getCategoryId(), Types.INTEGER);
            stmt.setObject(2, item.getLocationId(), Types.INTEGER);
            stmt.setString(3, item.getTitle());
            stmt.setString(4, item.getDescription());
            stmt.setBigDecimal(5, item.getPrice());
            stmt.setString(6, item.getCurrencyCode());
            stmt.setString(7, item.getCondition());
            stmt.setString(8, item.getStatus());
            stmt.setBoolean(9, item.getIsNegotiable() != null ? item.getIsNegotiable() : false);
            stmt.setInt(10, item.getItemId());
            stmt.setInt(11, item.getSellerId());
            
            int rows = stmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            logger.error("Failed to update item", e);
            return false;
        }
    }
    
    /**
     * Delete item (soft delete)
     */
    public boolean delete(int itemId, int sellerId) {
        String sql = "UPDATE items SET is_deleted = TRUE, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE item_id = ? AND seller_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            stmt.setInt(2, sellerId);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("Item deleted: {}", itemId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Failed to delete item", e);
            return false;
        }
    }
    
    /**
     * Increment view count
     */
    public void incrementViewCount(int itemId) {
        String sql = "UPDATE items SET view_count = view_count + 1 WHERE item_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            logger.error("Failed to increment view count", e);
        }
    }
    
    /**
     * Get item images
     */
    public List<ItemImage> getImages(int itemId) {
        String sql = "SELECT * FROM item_images WHERE item_id = ? ORDER BY display_order, image_id";
        List<ItemImage> images = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                ItemImage image = new ItemImage();
                image.setImageId(rs.getInt("image_id"));
                image.setItemId(rs.getInt("item_id"));
                image.setImageUrl(rs.getString("image_url"));
                image.setDisplayOrder(rs.getInt("display_order"));
                image.setIsPrimary(rs.getBoolean("is_primary"));
                image.setCreatedAt(rs.getTimestamp("created_at"));
                images.add(image);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get item images", e);
        }
        
        return images;
    }
    
    /**
     * Add item image
     */
    public ItemImage addImage(ItemImage image) {
        String sql = "INSERT INTO item_images (item_id, image_url, display_order, is_primary) " +
                    "VALUES (?, ?, ?, ?) RETURNING image_id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, image.getItemId());
            stmt.setString(2, image.getImageUrl());
            stmt.setInt(3, image.getDisplayOrder() != null ? image.getDisplayOrder() : 0);
            stmt.setBoolean(4, image.getIsPrimary() != null ? image.getIsPrimary() : false);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                image.setImageId(rs.getInt("image_id"));
                return image;
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to add item image", e);
            return null;
        }
    }
    
    /**
     * Map ResultSet to Item object
     */
    private Item mapResultSetToItem(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setItemId(rs.getInt("item_id"));
        item.setSellerId(rs.getInt("seller_id"));
        item.setSellerName(rs.getString("seller_name"));
        item.setSellerEmail(rs.getString("seller_email"));
        item.setSellerRating(rs.getDouble("seller_rating"));
        item.setCategoryId((Integer) rs.getObject("category_id"));
        item.setCategoryName(rs.getString("category_name"));
        item.setLocationId((Integer) rs.getObject("location_id"));
        item.setLocationName(rs.getString("location_name"));
        item.setTitle(rs.getString("title"));
        item.setDescription(rs.getString("description"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setCurrencyCode(rs.getString("currency_code"));
        item.setCondition(rs.getString("condition"));
        item.setStatus(rs.getString("status"));
        item.setViewCount(rs.getInt("view_count"));
        item.setFavoriteCount(rs.getInt("favorite_count"));
        item.setIsFeatured(rs.getBoolean("is_featured"));
        item.setIsNegotiable(rs.getBoolean("is_negotiable"));
        item.setFeaturedUntil(rs.getTimestamp("featured_until"));
        item.setIsDeleted(rs.getBoolean("is_deleted"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        item.setUpdatedAt(rs.getTimestamp("updated_at"));
        return item;
    }
}
