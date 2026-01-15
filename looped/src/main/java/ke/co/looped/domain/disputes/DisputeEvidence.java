package ke.co.looped.domain.disputes;

import java.sql.Timestamp;

/**
 * Dispute Evidence domain model
 */
public class DisputeEvidence {
    private Integer evidenceId;
    private Integer disputeId;
    private Integer uploadedBy;
    private String uploadedByName;
    private String evidenceType; // "image", "document", "text"
    private String evidenceUrl;
    private String description;
    private Timestamp createdAt;
    
    // Getters and Setters
    public Integer getEvidenceId() { return evidenceId; }
    public void setEvidenceId(Integer evidenceId) { this.evidenceId = evidenceId; }
    
    public Integer getDisputeId() { return disputeId; }
    public void setDisputeId(Integer disputeId) { this.disputeId = disputeId; }
    
    public Integer getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(Integer uploadedBy) { this.uploadedBy = uploadedBy; }
    
    public String getUploadedByName() { return uploadedByName; }
    public void setUploadedByName(String uploadedByName) { this.uploadedByName = uploadedByName; }
    
    public String getEvidenceType() { return evidenceType; }
    public void setEvidenceType(String evidenceType) { this.evidenceType = evidenceType; }
    
    public String getEvidenceUrl() { return evidenceUrl; }
    public void setEvidenceUrl(String evidenceUrl) { this.evidenceUrl = evidenceUrl; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
