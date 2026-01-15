package ke.co.looped.domain.sales;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Escrow Transaction domain model
 */
public class EscrowTransaction {
    private Integer escrowId;
    private Integer saleId;
    private BigDecimal amount;
    private String currencyCode;
    private String status;
    private String adminNotes;
    private Timestamp releasedAt;
    private Integer releasedBy;
    private String releasedByName;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    // Getters and Setters
    public Integer getEscrowId() { return escrowId; }
    public void setEscrowId(Integer escrowId) { this.escrowId = escrowId; }
    
    public Integer getSaleId() { return saleId; }
    public void setSaleId(Integer saleId) { this.saleId = saleId; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }
    
    public Timestamp getReleasedAt() { return releasedAt; }
    public void setReleasedAt(Timestamp releasedAt) { this.releasedAt = releasedAt; }
    
    public Integer getReleasedBy() { return releasedBy; }
    public void setReleasedBy(Integer releasedBy) { this.releasedBy = releasedBy; }
    
    public String getReleasedByName() { return releasedByName; }
    public void setReleasedByName(String releasedByName) { this.releasedByName = releasedByName; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    
    /**
     * Check if escrow can be released
     */
    public boolean canRelease() {
        return "held".equals(status);
    }
    
    /**
     * Check if escrow is active
     */
    public boolean isActive() {
        return "pending".equals(status) || "held".equals(status);
    }
}
