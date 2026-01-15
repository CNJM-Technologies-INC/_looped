package ke.co.looped.domain.sales;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Sale domain model
 */
public class Sale {
    private Integer saleId;
    private Integer itemId;
    private String itemName;
    private Integer sellerId;
    private String sellerName;
    private String sellerEmail;
    private String sellerPhone;
    private Integer buyerId;
    private String buyerName;
    private String buyerEmail;
    private String buyerPhone;
    private BigDecimal amount;
    private String currencyCode;
    private String status;
    private String paymentMethod;
    private String paymentReference;
    private Timestamp paymentReceivedAt;
    private Timestamp shippedAt;
    private Timestamp deliveredAt;
    private Timestamp completedAt;
    private Timestamp cancelledAt;
    private String cancellationReason;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    // Getters and Setters
    public Integer getSaleId() { return saleId; }
    public void setSaleId(Integer saleId) { this.saleId = saleId; }
    
    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    
    public Integer getSellerId() { return sellerId; }
    public void setSellerId(Integer sellerId) { this.sellerId = sellerId; }
    
    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    
    public String getSellerEmail() { return sellerEmail; }
    public void setSellerEmail(String sellerEmail) { this.sellerEmail = sellerEmail; }
    
    public String getSellerPhone() { return sellerPhone; }
    public void setSellerPhone(String sellerPhone) { this.sellerPhone = sellerPhone; }
    
    public Integer getBuyerId() { return buyerId; }
    public void setBuyerId(Integer buyerId) { this.buyerId = buyerId; }
    
    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }
    
    public String getBuyerEmail() { return buyerEmail; }
    public void setBuyerEmail(String buyerEmail) { this.buyerEmail = buyerEmail; }
    
    public String getBuyerPhone() { return buyerPhone; }
    public void setBuyerPhone(String buyerPhone) { this.buyerPhone = buyerPhone; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }
    
    public Timestamp getPaymentReceivedAt() { return paymentReceivedAt; }
    public void setPaymentReceivedAt(Timestamp paymentReceivedAt) { this.paymentReceivedAt = paymentReceivedAt; }
    
    public Timestamp getShippedAt() { return shippedAt; }
    public void setShippedAt(Timestamp shippedAt) { this.shippedAt = shippedAt; }
    
    public Timestamp getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(Timestamp deliveredAt) { this.deliveredAt = deliveredAt; }
    
    public Timestamp getCompletedAt() { return completedAt; }
    public void setCompletedAt(Timestamp completedAt) { this.completedAt = completedAt; }
    
    public Timestamp getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(Timestamp cancelledAt) { this.cancelledAt = cancelledAt; }
    
    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    
    /**
     * Check if sale is active
     */
    public boolean isActive() {
        return !"cancelled".equals(status) && !"completed".equals(status);
    }
    
    /**
     * Check if buyer can confirm delivery
     */
    public boolean canConfirmDelivery() {
        return "shipped".equals(status) || "delivered".equals(status);
    }
    
    /**
     * Check if seller can mark as shipped
     */
    public boolean canMarkShipped() {
        return "payment_received".equals(status);
    }
}
