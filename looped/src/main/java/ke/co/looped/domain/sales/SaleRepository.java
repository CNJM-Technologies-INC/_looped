package ke.co.looped.domain.sales;

import ke.co.looped.config.DatabaseConfig;
import ke.co.looped.util.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Sale Repository - Database access layer for sales
 */
public class SaleRepository {
    private static final Logger logger = Logger.getLogger(SaleRepository.class);
    
    /**
     * Create new sale
     */
    public Sale create(Sale sale) {
        String sql = "INSERT INTO sales (item_id, seller_id, buyer_id, amount, currency_code, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?) RETURNING sale_id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sale.getItemId());
            stmt.setInt(2, sale.getSellerId());
            stmt.setInt(3, sale.getBuyerId());
            stmt.setBigDecimal(4, sale.getAmount());
            stmt.setString(5, sale.getCurrencyCode());
            stmt.setString(6, sale.getStatus());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                sale.setSaleId(rs.getInt("sale_id"));
                logger.info("Sale created: {} (ID: {})", sale.getItemName(), sale.getSaleId());
                return sale;
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to create sale", e);
            return null;
        }
    }
    
    /**
     * Find sale by ID
     */
    public Sale findById(int saleId) {
        String sql = "SELECT s.*, " +
                    "i.name as item_name, " +
                    "seller.first_name || ' ' || seller.last_name as seller_name, " +
                    "seller.email as seller_email, seller.phone_number as seller_phone, " +
                    "buyer.first_name || ' ' || buyer.last_name as buyer_name, " +
                    "buyer.email as buyer_email, buyer.phone_number as buyer_phone " +
                    "FROM sales s " +
                    "JOIN items i ON s.item_id = i.item_id " +
                    "JOIN users seller ON s.seller_id = seller.user_id " +
                    "JOIN users buyer ON s.buyer_id = buyer.user_id " +
                    "WHERE s.sale_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, saleId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToSale(rs);
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to find sale by ID", e);
            return null;
        }
    }
    
    /**
     * Find sales by buyer
     */
    public List<Sale> findByBuyer(int buyerId, int limit, int offset) {
        String sql = "SELECT s.*, " +
                    "i.name as item_name, " +
                    "seller.first_name || ' ' || seller.last_name as seller_name, " +
                    "seller.email as seller_email, seller.phone_number as seller_phone, " +
                    "buyer.first_name || ' ' || buyer.last_name as buyer_name, " +
                    "buyer.email as buyer_email, buyer.phone_number as buyer_phone " +
                    "FROM sales s " +
                    "JOIN items i ON s.item_id = i.item_id " +
                    "JOIN users seller ON s.seller_id = seller.user_id " +
                    "JOIN users buyer ON s.buyer_id = buyer.user_id " +
                    "WHERE s.buyer_id = ? " +
                    "ORDER BY s.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Sale> sales = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, buyerId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                sales.add(mapResultSetToSale(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to find sales by buyer", e);
        }
        
        return sales;
    }
    
    /**
     * Find sales by seller
     */
    public List<Sale> findBySeller(int sellerId, int limit, int offset) {
        String sql = "SELECT s.*, " +
                    "i.name as item_name, " +
                    "seller.first_name || ' ' || seller.last_name as seller_name, " +
                    "seller.email as seller_email, seller.phone_number as seller_phone, " +
                    "buyer.first_name || ' ' || buyer.last_name as buyer_name, " +
                    "buyer.email as buyer_email, buyer.phone_number as buyer_phone " +
                    "FROM sales s " +
                    "JOIN items i ON s.item_id = i.item_id " +
                    "JOIN users seller ON s.seller_id = seller.user_id " +
                    "JOIN users buyer ON s.buyer_id = buyer.user_id " +
                    "WHERE s.seller_id = ? " +
                    "ORDER BY s.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Sale> sales = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sellerId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                sales.add(mapResultSetToSale(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to find sales by seller", e);
        }
        
        return sales;
    }
    
    /**
     * Update sale status
     */
    public boolean updateStatus(int saleId, String status) {
        String sql = "UPDATE sales SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE sale_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, saleId);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("Sale status updated: {} -> {}", saleId, status);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Failed to update sale status", e);
            return false;
        }
    }
    
    /**
     * Mark sale as shipped
     */
    public boolean markShipped(int saleId) {
        String sql = "UPDATE sales SET status = 'shipped', shipped_at = CURRENT_TIMESTAMP, " +
                    "updated_at = CURRENT_TIMESTAMP WHERE sale_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, saleId);
            int rows = stmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            logger.error("Failed to mark sale as shipped", e);
            return false;
        }
    }
    
    /**
     * Confirm delivery (buyer confirms receipt)
     */
    public boolean confirmDelivery(int saleId) {
        String sql = "UPDATE sales SET status = 'delivered', delivered_at = CURRENT_TIMESTAMP, " +
                    "updated_at = CURRENT_TIMESTAMP WHERE sale_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, saleId);
            int rows = stmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            logger.error("Failed to confirm delivery", e);
            return false;
        }
    }
    
    /**
     * Complete sale
     */
    public boolean completeSale(int saleId) {
        String sql = "UPDATE sales SET status = 'completed', completed_at = CURRENT_TIMESTAMP, " +
                    "updated_at = CURRENT_TIMESTAMP WHERE sale_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, saleId);
            int rows = stmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            logger.error("Failed to complete sale", e);
            return false;
        }
    }
    
    /**
     * Cancel sale
     */
    public boolean cancelSale(int saleId, String reason) {
        String sql = "UPDATE sales SET status = 'cancelled', cancelled_at = CURRENT_TIMESTAMP, " +
                    "cancellation_reason = ?, updated_at = CURRENT_TIMESTAMP WHERE sale_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, reason);
            stmt.setInt(2, saleId);
            
            int rows = stmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            logger.error("Failed to cancel sale", e);
            return false;
        }
    }
    
    /**
     * Create escrow transaction
     */
    public EscrowTransaction createEscrow(EscrowTransaction escrow) {
        String sql = "INSERT INTO escrow_transactions (sale_id, amount, currency_code, status) " +
                    "VALUES (?, ?, ?, ?) RETURNING escrow_id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, escrow.getSaleId());
            stmt.setBigDecimal(2, escrow.getAmount());
            stmt.setString(3, escrow.getCurrencyCode());
            stmt.setString(4, escrow.getStatus());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                escrow.setEscrowId(rs.getInt("escrow_id"));
                logger.info("Escrow created for sale: {}", escrow.getSaleId());
                return escrow;
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to create escrow", e);
            return null;
        }
    }
    
    /**
     * Find escrow by sale ID
     */
    public EscrowTransaction findEscrowBySale(int saleId) {
        String sql = "SELECT e.*, u.first_name || ' ' || u.last_name as released_by_name " +
                    "FROM escrow_transactions e " +
                    "LEFT JOIN users u ON e.released_by = u.user_id " +
                    "WHERE e.sale_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, saleId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToEscrow(rs);
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to find escrow by sale", e);
            return null;
        }
    }
    
    /**
     * Release escrow funds
     */
    public boolean releaseEscrow(int escrowId, int releasedBy, String notes) {
        String sql = "UPDATE escrow_transactions SET status = 'released', released_at = CURRENT_TIMESTAMP, " +
                    "released_by = ?, admin_notes = ?, updated_at = CURRENT_TIMESTAMP WHERE escrow_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, releasedBy);
            stmt.setString(2, notes);
            stmt.setInt(3, escrowId);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("Escrow released: {}", escrowId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Failed to release escrow", e);
            return false;
        }
    }
    
    /**
     * Map ResultSet to Sale object
     */
    private Sale mapResultSetToSale(ResultSet rs) throws SQLException {
        Sale sale = new Sale();
        sale.setSaleId(rs.getInt("sale_id"));
        sale.setItemId(rs.getInt("item_id"));
        sale.setItemName(rs.getString("item_name"));
        sale.setSellerId(rs.getInt("seller_id"));
        sale.setSellerName(rs.getString("seller_name"));
        sale.setSellerEmail(rs.getString("seller_email"));
        sale.setSellerPhone(rs.getString("seller_phone"));
        sale.setBuyerId(rs.getInt("buyer_id"));
        sale.setBuyerName(rs.getString("buyer_name"));
        sale.setBuyerEmail(rs.getString("buyer_email"));
        sale.setBuyerPhone(rs.getString("buyer_phone"));
        sale.setAmount(rs.getBigDecimal("amount"));
        sale.setCurrencyCode(rs.getString("currency_code"));
        sale.setStatus(rs.getString("status"));
        sale.setPaymentMethod(rs.getString("payment_method"));
        sale.setPaymentReference(rs.getString("payment_reference"));
        sale.setPaymentReceivedAt(rs.getTimestamp("payment_received_at"));
        sale.setShippedAt(rs.getTimestamp("shipped_at"));
        sale.setDeliveredAt(rs.getTimestamp("delivered_at"));
        sale.setCompletedAt(rs.getTimestamp("completed_at"));
        sale.setCancelledAt(rs.getTimestamp("cancelled_at"));
        sale.setCancellationReason(rs.getString("cancellation_reason"));
        sale.setCreatedAt(rs.getTimestamp("created_at"));
        sale.setUpdatedAt(rs.getTimestamp("updated_at"));
        return sale;
    }
    
    /**
     * Map ResultSet to EscrowTransaction object
     */
    private EscrowTransaction mapResultSetToEscrow(ResultSet rs) throws SQLException {
        EscrowTransaction escrow = new EscrowTransaction();
        escrow.setEscrowId(rs.getInt("escrow_id"));
        escrow.setSaleId(rs.getInt("sale_id"));
        escrow.setAmount(rs.getBigDecimal("amount"));
        escrow.setCurrencyCode(rs.getString("currency_code"));
        escrow.setStatus(rs.getString("status"));
        escrow.setAdminNotes(rs.getString("admin_notes"));
        escrow.setReleasedAt(rs.getTimestamp("released_at"));
        escrow.setReleasedBy((Integer) rs.getObject("released_by"));
        escrow.setReleasedByName(rs.getString("released_by_name"));
        escrow.setCreatedAt(rs.getTimestamp("created_at"));
        escrow.setUpdatedAt(rs.getTimestamp("updated_at"));
        return escrow;
    }
}
