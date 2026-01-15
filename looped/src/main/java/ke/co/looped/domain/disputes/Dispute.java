package ke.co.looped.domain.disputes;

import java.sql.Timestamp;

/**
 * Dispute domain model
 */
public class Dispute {
    private Integer disputeId;
    private Integer saleId;
    private String itemName;
    private Integer raisedBy;
    private String raisedByName;
    private String raisedByRole; // "buyer" or "seller"
    private String reason;
    private String description;
    private String status;
    private String resolution;
    private Integer resolvedBy;
    private String resolvedByName;
    private Timestamp resolvedAt;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    // Getters and Setters
    public Integer getDisputeId() { return disputeId; }
    public void setDisputeId(Integer disputeId) { this.disputeId = disputeId; }
    
    public Integer getSaleId() { return saleId; }
    public void setSaleId(Integer saleId) { this.saleId = saleId; }
    
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    
    public Integer getRaisedBy() { return raisedBy; }
    public void setRaisedBy(Integer raisedBy) { this.raisedBy = raisedBy; }
    
    public String getRaisedByName() { return raisedByName; }
    public void setRaisedByName(String raisedByName) { this.raisedByName = raisedByName; }
    
    public String getRaisedByRole() { return raisedByRole; }
    public void setRaisedByRole(String raisedByRole) { this.raisedByRole = raisedByRole; }
    
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }
    
    public Integer getResolvedBy() { return resolvedBy; }
    public void setResolvedBy(Integer resolvedBy) { this.resolvedBy = resolvedBy; }
    
    public String getResolvedByName() { return resolvedByName; }
    public void setResolvedByName(String resolvedByName) { this.resolvedByName = resolvedByName; }
    
    public Timestamp getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Timestamp resolvedAt) { this.resolvedAt = resolvedAt; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    
    /**
     * Check if dispute is open
     */
    public boolean isOpen() {
        return "open".equals(status) || "investigating".equals(status);
    }
    
    /**
     * Check if dispute is resolved
     */
    public boolean isResolved() {
        return "resolved".equals(status) || "closed".equals(status);
    }
}
