package ke.co.looped.domain.items;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Item domain model
 */
public class Item {
    private Integer itemId;
    private Integer sellerId;
    private String sellerName;
    private String sellerEmail;
    private Double sellerRating;
    private Integer categoryId;
    private String categoryName;
    private Integer locationId;
    private String locationName;
    private String title;
    private String description;
    private BigDecimal price;
    private String currencyCode;
    private String condition;
    private String status;
    private Integer viewCount;
    private Integer favoriteCount;
    private Boolean isFeatured;
    private Boolean isNegotiable;
    private Timestamp featuredUntil;
    private Boolean isDeleted;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    // Getters and Setters
    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    
    public Integer getSellerId() { return sellerId; }
    public void setSellerId(Integer sellerId) { this.sellerId = sellerId; }
    
    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    
    public String getSellerEmail() { return sellerEmail; }
    public void setSellerEmail(String sellerEmail) { this.sellerEmail = sellerEmail; }
    
    public Double getSellerRating() { return sellerRating; }
    public void setSellerRating(Double sellerRating) { this.sellerRating = sellerRating; }
    
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    
    public Integer getLocationId() { return locationId; }
    public void setLocationId(Integer locationId) { this.locationId = locationId; }
    
    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    
    public Integer getFavoriteCount() { return favoriteCount; }
    public void setFavoriteCount(Integer favoriteCount) { this.favoriteCount = favoriteCount; }
    
    public Boolean getIsFeatured() { return isFeatured; }
    public void setIsFeatured(Boolean isFeatured) { this.isFeatured = isFeatured; }
    
    public Boolean getIsNegotiable() { return isNegotiable; }
    public void setIsNegotiable(Boolean isNegotiable) { this.isNegotiable = isNegotiable; }
    
    public Timestamp getFeaturedUntil() { return featuredUntil; }
    public void setFeaturedUntil(Timestamp featuredUntil) { this.featuredUntil = featuredUntil; }
    
    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    
    /**
     * Check if item is available for sale
     */
    public boolean isAvailable() {
        return "available".equalsIgnoreCase(status) && 
               (isDeleted == null || !isDeleted);
    }
    
    /**
     * Check if item is featured and still active
     */
    public boolean isActiveFeatured() {
        if (isFeatured == null || !isFeatured) return false;
        if (featuredUntil == null) return true;
        return new Timestamp(System.currentTimeMillis()).before(featuredUntil);
    }
}
