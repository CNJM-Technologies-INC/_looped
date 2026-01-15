package ke.co.looped.domain.disputes;

import ke.co.looped.domain.sales.Sale;
import ke.co.looped.domain.sales.SaleRepository;
import ke.co.looped.util.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dispute Service - Business logic for dispute management
 */
public class DisputeService {
    private static final Logger logger = Logger.getLogger(DisputeService.class);
    private final DisputeRepository disputeRepository;
    private final SaleRepository saleRepository;
    
    public DisputeService(DisputeRepository disputeRepository, SaleRepository saleRepository) {
        this.disputeRepository = disputeRepository;
        this.saleRepository = saleRepository;
    }
    
    /**
     * Raise dispute
     */
    public Map<String, Object> raiseDispute(int saleId, int userId, String reason, String description) {
        Map<String, Object> response = new HashMap<>();
        
        // Validate input
        if (reason == null || reason.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Reason is required");
            return response;
        }
        
        if (description == null || description.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Description is required");
            return response;
        }
        
        // Get sale
        Sale sale = saleRepository.findById(saleId);
        if (sale == null) {
            response.put("success", false);
            response.put("message", "Sale not found");
            return response;
        }
        
        // Check if user is involved in the sale
        if (!sale.getSellerId().equals(userId) && !sale.getBuyerId().equals(userId)) {
            response.put("success", false);
            response.put("message", "You don't have permission to raise a dispute for this sale");
            return response;
        }
        
        // Check if dispute already exists
        Dispute existing = disputeRepository.findBySale(saleId);
        if (existing != null && existing.isOpen()) {
            response.put("success", false);
            response.put("message", "A dispute is already open for this sale");
            return response;
        }
        
        // Create dispute
        Dispute dispute = new Dispute();
        dispute.setSaleId(saleId);
        dispute.setRaisedBy(userId);
        dispute.setReason(reason.trim());
        dispute.setDescription(description.trim());
        dispute.setStatus("open");
        
        Dispute created = disputeRepository.create(dispute);
        if (created == null) {
            response.put("success", false);
            response.put("message", "Failed to create dispute");
            return response;
        }
        
        // Update sale status to disputed
        saleRepository.updateStatus(saleId, "disputed");
        
        logger.info("Dispute raised by user {} for sale: {}", userId, saleId);
        
        response.put("success", true);
        response.put("message", "Dispute raised successfully. An admin will investigate.");
        response.put("dispute", buildDisputeResponse(disputeRepository.findById(created.getDisputeId())));
        
        return response;
    }
    
    /**
     * Add evidence to dispute
     */
    public Map<String, Object> addEvidence(int disputeId, int userId, String evidenceType, 
                                          String evidenceUrl, String description) {
        Map<String, Object> response = new HashMap<>();
        
        // Get dispute
        Dispute dispute = disputeRepository.findById(disputeId);
        if (dispute == null) {
            response.put("success", false);
            response.put("message", "Dispute not found");
            return response;
        }
        
        // Get sale to check permissions
        Sale sale = saleRepository.findById(dispute.getSaleId());
        if (sale == null) {
            response.put("success", false);
            response.put("message", "Sale not found");
            return response;
        }
        
        // Check if user is involved in the sale
        if (!sale.getSellerId().equals(userId) && !sale.getBuyerId().equals(userId)) {
            response.put("success", false);
            response.put("message", "You don't have permission to add evidence to this dispute");
            return response;
        }
        
        // Check if dispute is still open
        if (!dispute.isOpen()) {
            response.put("success", false);
            response.put("message", "Cannot add evidence to a closed dispute");
            return response;
        }
        
        // Create evidence
        DisputeEvidence evidence = new DisputeEvidence();
        evidence.setDisputeId(disputeId);
        evidence.setUploadedBy(userId);
        evidence.setEvidenceType(evidenceType != null ? evidenceType : "text");
        evidence.setEvidenceUrl(evidenceUrl);
        evidence.setDescription(description);
        
        DisputeEvidence created = disputeRepository.addEvidence(evidence);
        if (created == null) {
            response.put("success", false);
            response.put("message", "Failed to add evidence");
            return response;
        }
        
        logger.info("Evidence added to dispute {} by user {}", disputeId, userId);
        
        response.put("success", true);
        response.put("message", "Evidence added successfully");
        response.put("evidence", created);
        
        return response;
    }
    
    /**
     * Get dispute by ID
     */
    public Map<String, Object> getDispute(int disputeId, int userId) {
        Map<String, Object> response = new HashMap<>();
        
        Dispute dispute = disputeRepository.findById(disputeId);
        if (dispute == null) {
            response.put("success", false);
            response.put("message", "Dispute not found");
            return response;
        }
        
        // Get sale to check permissions
        Sale sale = saleRepository.findById(dispute.getSaleId());
        if (sale == null) {
            response.put("success", false);
            response.put("message", "Sale not found");
            return response;
        }
        
        // Check if user is involved in the sale
        if (!sale.getSellerId().equals(userId) && !sale.getBuyerId().equals(userId)) {
            response.put("success", false);
            response.put("message", "You don't have permission to view this dispute");
            return response;
        }
        
        // Get evidence
        List<DisputeEvidence> evidence = disputeRepository.getEvidence(disputeId);
        
        response.put("success", true);
        response.put("dispute", buildDisputeResponse(dispute));
        response.put("evidence", evidence);
        
        return response;
    }
    
    /**
     * Get user's disputes
     */
    public Map<String, Object> getUserDisputes(int userId, int page, int pageSize) {
        Map<String, Object> response = new HashMap<>();
        
        int offset = (page - 1) * pageSize;
        List<Dispute> disputes = disputeRepository.findByUser(userId, pageSize, offset);
        
        response.put("success", true);
        response.put("disputes", disputes.stream().map(this::buildDisputeResponse).toList());
        response.put("page", page);
        response.put("pageSize", pageSize);
        response.put("count", disputes.size());
        
        return response;
    }
    
    /**
     * Resolve dispute (admin only - for now, any user can resolve for testing)
     */
    public Map<String, Object> resolveDispute(int disputeId, int resolvedBy, String resolution, String action) {
        Map<String, Object> response = new HashMap<>();
        
        Dispute dispute = disputeRepository.findById(disputeId);
        if (dispute == null) {
            response.put("success", false);
            response.put("message", "Dispute not found");
            return response;
        }
        
        if (!dispute.isOpen()) {
            response.put("success", false);
            response.put("message", "Dispute is already resolved");
            return response;
        }
        
        // Resolve dispute
        boolean resolved = disputeRepository.resolve(disputeId, resolvedBy, resolution);
        if (!resolved) {
            response.put("success", false);
            response.put("message", "Failed to resolve dispute");
            return response;
        }
        
        // Handle action (refund or release)
        Sale sale = saleRepository.findById(dispute.getSaleId());
        if (sale != null) {
            if ("refund".equals(action)) {
                // Refund buyer - update escrow status
                // In real implementation, process refund here
                saleRepository.updateStatus(sale.getSaleId(), "cancelled");
                logger.info("Dispute resolved with refund for sale: {}", sale.getSaleId());
            } else if ("release".equals(action)) {
                // Release to seller - complete sale
                saleRepository.completeSale(sale.getSaleId());
                logger.info("Dispute resolved with release for sale: {}", sale.getSaleId());
            }
        }
        
        logger.info("Dispute resolved: {} by user: {}", disputeId, resolvedBy);
        
        response.put("success", true);
        response.put("message", "Dispute resolved successfully");
        response.put("dispute", buildDisputeResponse(disputeRepository.findById(disputeId)));
        
        return response;
    }
    
    /**
     * Build dispute response
     */
    private Map<String, Object> buildDisputeResponse(Dispute dispute) {
        Map<String, Object> disputeMap = new HashMap<>();
        disputeMap.put("disputeId", dispute.getDisputeId());
        disputeMap.put("saleId", dispute.getSaleId());
        disputeMap.put("itemName", dispute.getItemName());
        disputeMap.put("reason", dispute.getReason());
        disputeMap.put("description", dispute.getDescription());
        disputeMap.put("status", dispute.getStatus());
        disputeMap.put("createdAt", dispute.getCreatedAt());
        
        // Raised by
        Map<String, Object> raisedBy = new HashMap<>();
        raisedBy.put("userId", dispute.getRaisedBy());
        raisedBy.put("name", dispute.getRaisedByName());
        raisedBy.put("role", dispute.getRaisedByRole());
        disputeMap.put("raisedBy", raisedBy);
        
        // Resolution info
        if (dispute.isResolved()) {
            disputeMap.put("resolution", dispute.getResolution());
            disputeMap.put("resolvedAt", dispute.getResolvedAt());
            if (dispute.getResolvedBy() != null) {
                Map<String, Object> resolvedBy = new HashMap<>();
                resolvedBy.put("userId", dispute.getResolvedBy());
                resolvedBy.put("name", dispute.getResolvedByName());
                disputeMap.put("resolvedBy", resolvedBy);
            }
        }
        
        return disputeMap;
    }
}
