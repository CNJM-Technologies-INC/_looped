package ke.co.looped.domain.items;

import ke.co.looped.util.Logger;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Item Service - Business logic for item operations
 */
public class ItemService {
    private static final Logger logger = Logger.getLogger(ItemService.class);
    private final ItemRepository itemRepository;
    
    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }
    
    /**
     * Create new item
     */
    public Map<String, Object> createItem(CreateItemRequest request, int sellerId) {
        Map<String, Object> response = new HashMap<>();
        
        // Validate input
        if (request.title == null || request.title.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Title is required");
            return response;
        }
        
        if (request.description == null || request.description.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Description is required");
            return response;
        }
        
        if (request.price == null || request.price.compareTo(BigDecimal.ZERO) <= 0) {
            response.put("success", false);
            response.put("message", "Valid price is required");
            return response;
        }
        
        if (request.condition == null || request.condition.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Condition is required");
            return response;
        }
        
        // Create item
        Item item = new Item();
        item.setSellerId(sellerId);
        item.setCategoryId(request.categoryId);
        item.setLocationId(request.locationId);
        item.setTitle(request.title.trim());
        item.setDescription(request.description.trim());
        item.setPrice(request.price);
        item.setCurrencyCode(request.currencyCode != null ? request.currencyCode : "KES");
        item.setCondition(request.condition);
        item.setStatus("available");
        item.setIsNegotiable(request.isNegotiable != null ? request.isNegotiable : false);
        
        Item created = itemRepository.create(item);
        if (created == null) {
            response.put("success", false);
            response.put("message", "Failed to create item");
            return response;
        }
        
        logger.info("Item created by user {}: {} (ID: {})", sellerId, created.getTitle(), created.getItemId());
        
        response.put("success", true);
        response.put("message", "Item created successfully");
        response.put("item", buildItemResponse(created));
        
        return response;
    }
    
    /**
     * Update item
     */
    public Map<String, Object> updateItem(int itemId, UpdateItemRequest request, int sellerId) {
        Map<String, Object> response = new HashMap<>();
        
        // Get existing item
        Item item = itemRepository.findById(itemId);
        if (item == null) {
            response.put("success", false);
            response.put("message", "Item not found");
            return response;
        }
        
        // Check ownership
        if (!item.getSellerId().equals(sellerId)) {
            response.put("success", false);
            response.put("message", "You don't have permission to update this item");
            return response;
        }
        
        // Update fields
        if (request.title != null) item.setTitle(request.title.trim());
        if (request.description != null) item.setDescription(request.description.trim());
        if (request.price != null) item.setPrice(request.price);
        if (request.currencyCode != null) item.setCurrencyCode(request.currencyCode);
        if (request.condition != null) item.setCondition(request.condition);
        if (request.status != null) item.setStatus(request.status);
        if (request.categoryId != null) item.setCategoryId(request.categoryId);
        if (request.locationId != null) item.setLocationId(request.locationId);
        if (request.isNegotiable != null) item.setIsNegotiable(request.isNegotiable);
        
        boolean updated = itemRepository.update(item);
        if (!updated) {
            response.put("success", false);
            response.put("message", "Failed to update item");
            return response;
        }
        
        logger.info("Item updated by user {}: {} (ID: {})", sellerId, item.getTitle(), itemId);
        
        response.put("success", true);
        response.put("message", "Item updated successfully");
        response.put("item", buildItemResponse(itemRepository.findById(itemId)));
        
        return response;
    }
    
    /**
     * Delete item
     */
    public Map<String, Object> deleteItem(int itemId, int sellerId) {
        Map<String, Object> response = new HashMap<>();
        
        // Get existing item
        Item item = itemRepository.findById(itemId);
        if (item == null) {
            response.put("success", false);
            response.put("message", "Item not found");
            return response;
        }
        
        // Check ownership
        if (!item.getSellerId().equals(sellerId)) {
            response.put("success", false);
            response.put("message", "You don't have permission to delete this item");
            return response;
        }
        
        boolean deleted = itemRepository.delete(itemId, sellerId);
        if (!deleted) {
            response.put("success", false);
            response.put("message", "Failed to delete item");
            return response;
        }
        
        logger.info("Item deleted by user {}: {} (ID: {})", sellerId, item.getTitle(), itemId);
        
        response.put("success", true);
        response.put("message", "Item deleted successfully");
        
        return response;
    }
    
    /**
     * Get item by ID
     */
    public Map<String, Object> getItem(int itemId) {
        Map<String, Object> response = new HashMap<>();
        
        Item item = itemRepository.findById(itemId);
        if (item == null) {
            response.put("success", false);
            response.put("message", "Item not found");
            return response;
        }
        
        // Increment view count
        itemRepository.incrementViewCount(itemId);
        
        // Get images
        List<ItemImage> images = itemRepository.getImages(itemId);
        
        response.put("success", true);
        response.put("item", buildItemResponse(item));
        response.put("images", images);
        
        return response;
    }
    
    /**
     * List all items
     */
    public Map<String, Object> listItems(int page, int pageSize) {
        Map<String, Object> response = new HashMap<>();
        
        int offset = (page - 1) * pageSize;
        List<Item> items = itemRepository.findAll(pageSize, offset);
        
        response.put("success", true);
        response.put("items", items.stream().map(this::buildItemResponse).toList());
        response.put("page", page);
        response.put("pageSize", pageSize);
        response.put("count", items.size());
        
        return response;
    }
    
    /**
     * List items by seller
     */
    public Map<String, Object> listItemsBySeller(int sellerId, int page, int pageSize) {
        Map<String, Object> response = new HashMap<>();
        
        int offset = (page - 1) * pageSize;
        List<Item> items = itemRepository.findBySeller(sellerId, pageSize, offset);
        
        response.put("success", true);
        response.put("items", items.stream().map(this::buildItemResponse).toList());
        response.put("page", page);
        response.put("pageSize", pageSize);
        response.put("count", items.size());
        
        return response;
    }
    
    /**
     * List items by category
     */
    public Map<String, Object> listItemsByCategory(int categoryId, int page, int pageSize) {
        Map<String, Object> response = new HashMap<>();
        
        int offset = (page - 1) * pageSize;
        List<Item> items = itemRepository.findByCategory(categoryId, pageSize, offset);
        
        response.put("success", true);
        response.put("items", items.stream().map(this::buildItemResponse).toList());
        response.put("page", page);
        response.put("pageSize", pageSize);
        response.put("count", items.size());
        
        return response;
    }
    
    /**
     * Search items
     */
    public Map<String, Object> searchItems(String query, int page, int pageSize) {
        Map<String, Object> response = new HashMap<>();
        
        if (query == null || query.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Search query is required");
            return response;
        }
        
        int offset = (page - 1) * pageSize;
        List<Item> items = itemRepository.search(query.trim(), pageSize, offset);
        
        response.put("success", true);
        response.put("items", items.stream().map(this::buildItemResponse).toList());
        response.put("query", query);
        response.put("page", page);
        response.put("pageSize", pageSize);
        response.put("count", items.size());
        
        return response;
    }
    
    /**
     * Add image to item
     */
    public Map<String, Object> addImage(int itemId, String imageUrl, int sellerId, boolean isPrimary) {
        Map<String, Object> response = new HashMap<>();
        
        // Get existing item
        Item item = itemRepository.findById(itemId);
        if (item == null) {
            response.put("success", false);
            response.put("message", "Item not found");
            return response;
        }
        
        // Check ownership
        if (!item.getSellerId().equals(sellerId)) {
            response.put("success", false);
            response.put("message", "You don't have permission to add images to this item");
            return response;
        }
        
        // Get current images count for display order
        List<ItemImage> existingImages = itemRepository.getImages(itemId);
        
        ItemImage image = new ItemImage();
        image.setItemId(itemId);
        image.setImageUrl(imageUrl);
        image.setDisplayOrder(existingImages.size());
        image.setIsPrimary(isPrimary);
        
        ItemImage created = itemRepository.addImage(image);
        if (created == null) {
            response.put("success", false);
            response.put("message", "Failed to add image");
            return response;
        }
        
        response.put("success", true);
        response.put("message", "Image added successfully");
        response.put("image", created);
        
        return response;
    }
    
    /**
     * Build item response (with seller info)
     */
    private Map<String, Object> buildItemResponse(Item item) {
        Map<String, Object> itemMap = new HashMap<>();
        itemMap.put("itemId", item.getItemId());
        itemMap.put("title", item.getTitle());
        itemMap.put("description", item.getDescription());
        itemMap.put("price", item.getPrice());
        itemMap.put("currencyCode", item.getCurrencyCode());
        itemMap.put("condition", item.getCondition());
        itemMap.put("status", item.getStatus());
        itemMap.put("isNegotiable", item.getIsNegotiable());
        itemMap.put("viewCount", item.getViewCount());
        itemMap.put("favoriteCount", item.getFavoriteCount());
        itemMap.put("isFeatured", item.getIsFeatured());
        itemMap.put("createdAt", item.getCreatedAt());
        itemMap.put("updatedAt", item.getUpdatedAt());
        
        // Category
        if (item.getCategoryId() != null) {
            Map<String, Object> category = new HashMap<>();
            category.put("categoryId", item.getCategoryId());
            category.put("name", item.getCategoryName());
            itemMap.put("category", category);
        }
        
        // Location
        if (item.getLocationId() != null) {
            Map<String, Object> location = new HashMap<>();
            location.put("locationId", item.getLocationId());
            location.put("name", item.getLocationName());
            itemMap.put("location", location);
        }
        
        // Seller
        Map<String, Object> seller = new HashMap<>();
        seller.put("sellerId", item.getSellerId());
        seller.put("name", item.getSellerName());
        seller.put("rating", item.getSellerRating());
        itemMap.put("seller", seller);
        
        return itemMap;
    }
    
    /**
     * Create item request
     */
    public static class CreateItemRequest {
        public String title;
        public String description;
        public BigDecimal price;
        public String currencyCode;
        public String condition;
        public Integer categoryId;
        public Integer locationId;
        public Boolean isNegotiable;
    }
    
    /**
     * Update item request
     */
    public static class UpdateItemRequest {
        public String title;
        public String description;
        public BigDecimal price;
        public String currencyCode;
        public String condition;
        public String status;
        public Integer categoryId;
        public Integer locationId;
        public Boolean isNegotiable;
    }
}
