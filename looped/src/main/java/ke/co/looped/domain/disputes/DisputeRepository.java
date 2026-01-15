package ke.co.looped.domain.disputes;

import ke.co.looped.config.DatabaseConfig;
import ke.co.looped.util.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Dispute Repository - Database access layer for disputes
 */
public class DisputeRepository {
    private static final Logger logger = Logger.getLogger(DisputeRepository.class);
    
    /**
     * Create new dispute
     */
    public Dispute create(Dispute dispute) {
        String sql = "INSERT INTO disputes (sale_id, raised_by, reason, description, status) " +
                    "VALUES (?, ?, ?, ?, ?) RETURNING dispute_id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, dispute.getSaleId());
            stmt.setInt(2, dispute.getRaisedBy());
            stmt.setString(3, dispute.getReason());
            stmt.setString(4, dispute.getDescription());
            stmt.setString(5, dispute.getStatus());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                dispute.setDisputeId(rs.getInt("dispute_id"));
                logger.info("Dispute created: {} for sale: {}", dispute.getDisputeId(), dispute.getSaleId());
                return dispute;
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to create dispute", e);
            return null;
        }
    }
    
    /**
     * Find dispute by ID
     */
    public Dispute findById(int disputeId) {
        String sql = "SELECT d.*, " +
                    "s.item_id, i.name as item_name, " +
                    "raiser.first_name || ' ' || raiser.last_name as raised_by_name, " +
                    "CASE WHEN s.buyer_id = d.raised_by THEN 'buyer' ELSE 'seller' END as raised_by_role, " +
                    "resolver.first_name || ' ' || resolver.last_name as resolved_by_name " +
                    "FROM disputes d " +
                    "JOIN sales s ON d.sale_id = s.sale_id " +
                    "JOIN items i ON s.item_id = i.item_id " +
                    "JOIN users raiser ON d.raised_by = raiser.user_id " +
                    "LEFT JOIN users resolver ON d.resolved_by = resolver.user_id " +
                    "WHERE d.dispute_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, disputeId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDispute(rs);
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to find dispute by ID", e);
            return null;
        }
    }
    
    /**
     * Find dispute by sale ID
     */
    public Dispute findBySale(int saleId) {
        String sql = "SELECT d.*, " +
                    "s.item_id, i.name as item_name, " +
                    "raiser.first_name || ' ' || raiser.last_name as raised_by_name, " +
                    "CASE WHEN s.buyer_id = d.raised_by THEN 'buyer' ELSE 'seller' END as raised_by_role, " +
                    "resolver.first_name || ' ' || resolver.last_name as resolved_by_name " +
                    "FROM disputes d " +
                    "JOIN sales s ON d.sale_id = s.sale_id " +
                    "JOIN items i ON s.item_id = i.item_id " +
                    "JOIN users raiser ON d.raised_by = raiser.user_id " +
                    "LEFT JOIN users resolver ON d.resolved_by = resolver.user_id " +
                    "WHERE d.sale_id = ? " +
                    "ORDER BY d.created_at DESC LIMIT 1";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, saleId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDispute(rs);
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to find dispute by sale", e);
            return null;
        }
    }
    
    /**
     * Find disputes by user
     */
    public List<Dispute> findByUser(int userId, int limit, int offset) {
        String sql = "SELECT d.*, " +
                    "s.item_id, i.name as item_name, " +
                    "raiser.first_name || ' ' || raiser.last_name as raised_by_name, " +
                    "CASE WHEN s.buyer_id = d.raised_by THEN 'buyer' ELSE 'seller' END as raised_by_role, " +
                    "resolver.first_name || ' ' || resolver.last_name as resolved_by_name " +
                    "FROM disputes d " +
                    "JOIN sales s ON d.sale_id = s.sale_id " +
                    "JOIN items i ON s.item_id = i.item_id " +
                    "JOIN users raiser ON d.raised_by = raiser.user_id " +
                    "LEFT JOIN users resolver ON d.resolved_by = resolver.user_id " +
                    "WHERE (s.buyer_id = ? OR s.seller_id = ?) " +
                    "ORDER BY d.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Dispute> disputes = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setInt(3, limit);
            stmt.setInt(4, offset);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                disputes.add(mapResultSetToDispute(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to find disputes by user", e);
        }
        
        return disputes;
    }
    
    /**
     * Update dispute status
     */
    public boolean updateStatus(int disputeId, String status) {
        String sql = "UPDATE disputes SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE dispute_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, disputeId);
            
            int rows = stmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            logger.error("Failed to update dispute status", e);
            return false;
        }
    }
    
    /**
     * Resolve dispute
     */
    public boolean resolve(int disputeId, int resolvedBy, String resolution) {
        String sql = "UPDATE disputes SET status = 'resolved', resolution = ?, resolved_by = ?, " +
                    "resolved_at = CURRENT_TIMESTAMP, updated_at = CURRENT_TIMESTAMP WHERE dispute_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, resolution);
            stmt.setInt(2, resolvedBy);
            stmt.setInt(3, disputeId);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("Dispute resolved: {}", disputeId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Failed to resolve dispute", e);
            return false;
        }
    }
    
    /**
     * Add evidence to dispute
     */
    public DisputeEvidence addEvidence(DisputeEvidence evidence) {
        String sql = "INSERT INTO dispute_evidence (dispute_id, uploaded_by, evidence_type, evidence_url, description) " +
                    "VALUES (?, ?, ?, ?, ?) RETURNING evidence_id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, evidence.getDisputeId());
            stmt.setInt(2, evidence.getUploadedBy());
            stmt.setString(3, evidence.getEvidenceType());
            stmt.setString(4, evidence.getEvidenceUrl());
            stmt.setString(5, evidence.getDescription());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                evidence.setEvidenceId(rs.getInt("evidence_id"));
                logger.info("Evidence added to dispute: {}", evidence.getDisputeId());
                return evidence;
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to add evidence", e);
            return null;
        }
    }
    
    /**
     * Get evidence for dispute
     */
    public List<DisputeEvidence> getEvidence(int disputeId) {
        String sql = "SELECT e.*, u.first_name || ' ' || u.last_name as uploaded_by_name " +
                    "FROM dispute_evidence e " +
                    "JOIN users u ON e.uploaded_by = u.user_id " +
                    "WHERE e.dispute_id = ? " +
                    "ORDER BY e.created_at";
        
        List<DisputeEvidence> evidenceList = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, disputeId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                DisputeEvidence evidence = new DisputeEvidence();
                evidence.setEvidenceId(rs.getInt("evidence_id"));
                evidence.setDisputeId(rs.getInt("dispute_id"));
                evidence.setUploadedBy(rs.getInt("uploaded_by"));
                evidence.setUploadedByName(rs.getString("uploaded_by_name"));
                evidence.setEvidenceType(rs.getString("evidence_type"));
                evidence.setEvidenceUrl(rs.getString("evidence_url"));
                evidence.setDescription(rs.getString("description"));
                evidence.setCreatedAt(rs.getTimestamp("created_at"));
                evidenceList.add(evidence);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get evidence", e);
        }
        
        return evidenceList;
    }
    
    /**
     * Map ResultSet to Dispute object
     */
    private Dispute mapResultSetToDispute(ResultSet rs) throws SQLException {
        Dispute dispute = new Dispute();
        dispute.setDisputeId(rs.getInt("dispute_id"));
        dispute.setSaleId(rs.getInt("sale_id"));
        dispute.setItemName(rs.getString("item_name"));
        dispute.setRaisedBy(rs.getInt("raised_by"));
        dispute.setRaisedByName(rs.getString("raised_by_name"));
        dispute.setRaisedByRole(rs.getString("raised_by_role"));
        dispute.setReason(rs.getString("reason"));
        dispute.setDescription(rs.getString("description"));
        dispute.setStatus(rs.getString("status"));
        dispute.setResolution(rs.getString("resolution"));
        dispute.setResolvedBy((Integer) rs.getObject("resolved_by"));
        dispute.setResolvedByName(rs.getString("resolved_by_name"));
        dispute.setResolvedAt(rs.getTimestamp("resolved_at"));
        dispute.setCreatedAt(rs.getTimestamp("created_at"));
        dispute.setUpdatedAt(rs.getTimestamp("updated_at"));
        return dispute;
    }
}
