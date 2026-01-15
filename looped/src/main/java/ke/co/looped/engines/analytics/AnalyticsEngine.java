package ke.co.looped.engines.analytics;

import ke.co.looped.config.DatabaseConfig;
import ke.co.looped.core.Engine;
import ke.co.looped.core.EngineResult;
import ke.co.looped.util.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Analytics Engine - Marketplace metrics and monitoring
 */
public class AnalyticsEngine implements Engine {
    private static final Logger logger = Logger.getLogger(AnalyticsEngine.class);
    private boolean initialized = false;
    
    @Override
    public String getName() {
        return "AnalyticsEngine";
    }
    
    @Override
    public boolean isAvailable() {
        return initialized;
    }
    
    @Override
    public EngineResult initialize() {
        try {
            logger.info("Initializing AnalyticsEngine");
            initialized = true;
            return EngineResult.success(null, "AnalyticsEngine initialized");
        } catch (Exception e) {
            logger.error("Failed to initialize AnalyticsEngine", e);
            return EngineResult.failure("AnalyticsEngine initialization failed", e);
        }
    }
    
    @Override
    public void shutdown() {
        logger.info("Shutting down AnalyticsEngine");
        initialized = false;
    }
    
    /**
     * Get marketplace overview statistics
     */
    public Map<String, Object> getMarketplaceOverview() {
        Map<String, Object> stats = new HashMap<>();
        
        try (Connection conn = DatabaseConfig.getConnection()) {
            // Total users
            stats.put("totalUsers", getCount(conn, "SELECT COUNT(*) FROM users WHERE is_deleted = FALSE"));
            stats.put("activeUsers", getCount(conn, "SELECT COUNT(*) FROM users WHERE is_active = TRUE AND is_deleted = FALSE"));
            stats.put("verifiedUsers", getCount(conn, "SELECT COUNT(*) FROM users WHERE email_verified = TRUE AND is_deleted = FALSE"));
            
            // Total items
            stats.put("totalItems", getCount(conn, "SELECT COUNT(*) FROM items WHERE is_deleted = FALSE"));
            stats.put("availableItems", getCount(conn, "SELECT COUNT(*) FROM items WHERE status = 'available' AND is_deleted = FALSE"));
            stats.put("soldItems", getCount(conn, "SELECT COUNT(*) FROM items WHERE status = 'sold' AND is_deleted = FALSE"));
            
            // Sales
            stats.put("totalSales", getCount(conn, "SELECT COUNT(*) FROM sales"));
            stats.put("completedSales", getCount(conn, "SELECT COUNT(*) FROM sales WHERE status = 'completed'"));
            stats.put("activeSales", getCount(conn, "SELECT COUNT(*) FROM sales WHERE status NOT IN ('completed', 'cancelled')"));
            
            // Revenue
            stats.put("totalRevenue", getSum(conn, "SELECT SUM(amount) FROM sales WHERE status = 'completed'"));
            
            // Disputes
            stats.put("totalDisputes", getCount(conn, "SELECT COUNT(*) FROM disputes"));
            stats.put("openDisputes", getCount(conn, "SELECT COUNT(*) FROM disputes WHERE status IN ('open', 'investigating')"));
            
            // Categories
            stats.put("totalCategories", getCount(conn, "SELECT COUNT(*) FROM categories WHERE is_active = TRUE"));
            
        } catch (SQLException e) {
            logger.error("Failed to get marketplace overview", e);
        }
        
        return stats;
    }
    
    /**
     * Get seller performance metrics
     */
    public List<Map<String, Object>> getSellerPerformance(int limit) {
        List<Map<String, Object>> sellers = new ArrayList<>();
        
        String sql = "SELECT " +
                    "u.user_id, " +
                    "u.first_name || ' ' || u.last_name as name, " +
                    "u.email, " +
                    "u.rating, " +
                    "u.created_at as joined_at, " +
                    "COUNT(DISTINCT i.item_id) as total_items, " +
                    "COUNT(DISTINCT CASE WHEN i.status = 'available' THEN i.item_id END) as available_items, " +
                    "COUNT(DISTINCT CASE WHEN i.status = 'sold' THEN i.item_id END) as sold_items, " +
                    "COUNT(DISTINCT s.sale_id) as total_sales, " +
                    "COALESCE(SUM(CASE WHEN s.status = 'completed' THEN s.amount ELSE 0 END), 0) as total_revenue, " +
                    "MIN(i.created_at) as first_item_date, " +
                    "MAX(s.completed_at) as last_sale_date, " +
                    "EXTRACT(EPOCH FROM (COALESCE(MIN(s.completed_at), CURRENT_TIMESTAMP) - u.created_at)) / 86400 as days_to_first_sale " +
                    "FROM users u " +
                    "LEFT JOIN items i ON u.user_id = i.seller_id AND i.is_deleted = FALSE " +
                    "LEFT JOIN sales s ON u.user_id = s.seller_id " +
                    "WHERE u.role_id = (SELECT role_id FROM roles WHERE role_name = 'user') " +
                    "AND u.is_deleted = FALSE " +
                    "GROUP BY u.user_id, u.first_name, u.last_name, u.email, u.rating, u.created_at " +
                    "ORDER BY total_revenue DESC, total_sales DESC " +
                    "LIMIT ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Map<String, Object> seller = new HashMap<>();
                seller.put("userId", rs.getInt("user_id"));
                seller.put("name", rs.getString("name"));
                seller.put("email", rs.getString("email"));
                seller.put("rating", rs.getDouble("rating"));
                seller.put("joinedAt", rs.getTimestamp("joined_at"));
                seller.put("totalItems", rs.getInt("total_items"));
                seller.put("availableItems", rs.getInt("available_items"));
                seller.put("soldItems", rs.getInt("sold_items"));
                seller.put("totalSales", rs.getInt("total_sales"));
                seller.put("totalRevenue", rs.getBigDecimal("total_revenue"));
                seller.put("firstItemDate", rs.getTimestamp("first_item_date"));
                seller.put("lastSaleDate", rs.getTimestamp("last_sale_date"));
                seller.put("daysToFirstSale", rs.getDouble("days_to_first_sale"));
                sellers.add(seller);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get seller performance", e);
        }
        
        return sellers;
    }
    
    /**
     * Get inactive sellers (no items or sales)
     */
    public List<Map<String, Object>> getInactiveSellers(int daysInactive) {
        List<Map<String, Object>> sellers = new ArrayList<>();
        
        String sql = "SELECT " +
                    "u.user_id, " +
                    "u.first_name || ' ' || u.last_name as name, " +
                    "u.email, " +
                    "u.created_at as joined_at, " +
                    "EXTRACT(EPOCH FROM (CURRENT_TIMESTAMP - u.created_at)) / 86400 as days_since_joined, " +
                    "COUNT(i.item_id) as total_items " +
                    "FROM users u " +
                    "LEFT JOIN items i ON u.user_id = i.seller_id AND i.is_deleted = FALSE " +
                    "WHERE u.role_id = (SELECT role_id FROM roles WHERE role_name = 'user') " +
                    "AND u.is_deleted = FALSE " +
                    "AND u.created_at < CURRENT_TIMESTAMP - INTERVAL '" + daysInactive + " days' " +
                    "GROUP BY u.user_id, u.first_name, u.last_name, u.email, u.created_at " +
                    "HAVING COUNT(i.item_id) = 0 " +
                    "ORDER BY u.created_at DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Map<String, Object> seller = new HashMap<>();
                seller.put("userId", rs.getInt("user_id"));
                seller.put("name", rs.getString("name"));
                seller.put("email", rs.getString("email"));
                seller.put("joinedAt", rs.getTimestamp("joined_at"));
                seller.put("daysSinceJoined", rs.getDouble("days_since_joined"));
                seller.put("totalItems", rs.getInt("total_items"));
                sellers.add(seller);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get inactive sellers", e);
        }
        
        return sellers;
    }
    
    /**
     * Get popular items
     */
    public List<Map<String, Object>> getPopularItems(int limit) {
        List<Map<String, Object>> items = new ArrayList<>();
        
        String sql = "SELECT " +
                    "i.item_id, " +
                    "i.name as title, " +
                    "i.price, " +
                    "i.currency_code, " +
                    "i.view_count, " +
                    "i.status, " +
                    "u.first_name || ' ' || u.last_name as seller_name, " +
                    "c.name as category_name " +
                    "FROM items i " +
                    "JOIN users u ON i.seller_id = u.user_id " +
                    "LEFT JOIN categories c ON i.category_id = c.category_id " +
                    "WHERE i.is_deleted = FALSE " +
                    "ORDER BY i.view_count DESC, i.created_at DESC " +
                    "LIMIT ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("itemId", rs.getInt("item_id"));
                item.put("title", rs.getString("title"));
                item.put("price", rs.getBigDecimal("price"));
                item.put("currencyCode", rs.getString("currency_code"));
                item.put("viewCount", rs.getInt("view_count"));
                item.put("status", rs.getString("status"));
                item.put("sellerName", rs.getString("seller_name"));
                item.put("categoryName", rs.getString("category_name"));
                items.add(item);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get popular items", e);
        }
        
        return items;
    }
    
    /**
     * Get sales trends (last 30 days)
     */
    public List<Map<String, Object>> getSalesTrends() {
        List<Map<String, Object>> trends = new ArrayList<>();
        
        String sql = "SELECT " +
                    "DATE(created_at) as date, " +
                    "COUNT(*) as sales_count, " +
                    "SUM(amount) as total_amount " +
                    "FROM sales " +
                    "WHERE created_at >= CURRENT_DATE - INTERVAL '30 days' " +
                    "GROUP BY DATE(created_at) " +
                    "ORDER BY date DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Map<String, Object> trend = new HashMap<>();
                trend.put("date", rs.getDate("date"));
                trend.put("salesCount", rs.getInt("sales_count"));
                trend.put("totalAmount", rs.getBigDecimal("total_amount"));
                trends.add(trend);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get sales trends", e);
        }
        
        return trends;
    }
    
    /**
     * Get category performance
     */
    public List<Map<String, Object>> getCategoryPerformance() {
        List<Map<String, Object>> categories = new ArrayList<>();
        
        String sql = "SELECT " +
                    "c.category_id, " +
                    "c.name, " +
                    "COUNT(DISTINCT i.item_id) as total_items, " +
                    "COUNT(DISTINCT CASE WHEN i.status = 'sold' THEN i.item_id END) as sold_items, " +
                    "AVG(i.view_count) as avg_views " +
                    "FROM categories c " +
                    "LEFT JOIN items i ON c.category_id = i.category_id AND i.is_deleted = FALSE " +
                    "WHERE c.is_active = TRUE " +
                    "GROUP BY c.category_id, c.name " +
                    "ORDER BY total_items DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Map<String, Object> category = new HashMap<>();
                category.put("categoryId", rs.getInt("category_id"));
                category.put("name", rs.getString("name"));
                category.put("totalItems", rs.getInt("total_items"));
                category.put("soldItems", rs.getInt("sold_items"));
                category.put("avgViews", rs.getDouble("avg_views"));
                categories.add(category);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get category performance", e);
        }
        
        return categories;
    }
    
    /**
     * Helper: Get count from query
     */
    private int getCount(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    /**
     * Helper: Get sum from query
     */
    private double getSum(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.0;
    }
}
