package ke.co.looped.api.handlers;

import com.google.gson.JsonObject;
import io.undertow.server.HttpHandler;
import io.undertow.server.HttpServerExchange;
import io.undertow.util.Headers;
import ke.co.looped.domain.items.ItemService;
import ke.co.looped.engines.auth.AuthEngine;
import ke.co.looped.util.HTTP;
import ke.co.looped.util.JSON;
import ke.co.looped.util.Logger;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Item Handler
 * Handles item CRUD operations and search
 */
public class ItemHandler {
    private static final Logger logger = Logger.getLogger(ItemHandler.class);
    private final ItemService itemService;
    private final AuthEngine authEngine;
    
    public ItemHandler(ItemService itemService, AuthEngine authEngine) {
        this.itemService = itemService;
        this.authEngine = authEngine;
    }
    
    /**
     * POST /api/v1/items - Create new item
     */
    public HttpHandler create() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                JsonObject body = HTTP.parseJsonBody(exchange);
                
                ItemService.CreateItemRequest request = new ItemService.CreateItemRequest();
                request.title = JSON.getString(body, "title");
                request.description = JSON.getString(body, "description");
                
                String priceStr = JSON.getString(body, "price");
                if (priceStr != null) {
                    request.price = new BigDecimal(priceStr);
                }
                
                request.currencyCode = JSON.getString(body, "currencyCode");
                request.condition = JSON.getString(body, "condition");
                request.categoryId = JSON.getInt(body, "categoryId");
                request.locationId = JSON.getInt(body, "locationId");
                request.isNegotiable = JSON.getBoolean(body, "isNegotiable");
                
                Map<String, Object> response = itemService.createItem(request, tokenData.userId);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 201, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (Exception e) {
                logger.error("Failed to create item", e);
                HTTP.sendError(exchange, 500, "Failed to create item");
            }
        };
    }
    
    /**
     * GET /api/v1/items/{id} - Get item by ID
     */
    public HttpHandler getById() {
        return exchange -> {
            try {
                String itemIdStr = HTTP.getPathParam(exchange, "id");
                if (itemIdStr == null) {
                    HTTP.sendError(exchange, 400, "Item ID is required");
                    return;
                }
                
                int itemId = Integer.parseInt(itemIdStr);
                Map<String, Object> response = itemService.getItem(itemId);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 404, response);
                }
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid item ID");
            } catch (Exception e) {
                logger.error("Failed to get item", e);
                HTTP.sendError(exchange, 500, "Failed to get item");
            }
        };
    }
    
    /**
     * PUT /api/v1/items/{id} - Update item
     */
    public HttpHandler update() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                String itemIdStr = HTTP.getPathParam(exchange, "id");
                if (itemIdStr == null) {
                    HTTP.sendError(exchange, 400, "Item ID is required");
                    return;
                }
                
                int itemId = Integer.parseInt(itemIdStr);
                JsonObject body = HTTP.parseJsonBody(exchange);
                
                ItemService.UpdateItemRequest request = new ItemService.UpdateItemRequest();
                request.title = JSON.getString(body, "title");
                request.description = JSON.getString(body, "description");
                
                String priceStr = JSON.getString(body, "price");
                if (priceStr != null) {
                    request.price = new BigDecimal(priceStr);
                }
                
                request.currencyCode = JSON.getString(body, "currencyCode");
                request.condition = JSON.getString(body, "condition");
                request.status = JSON.getString(body, "status");
                request.categoryId = JSON.getInt(body, "categoryId");
                request.locationId = JSON.getInt(body, "locationId");
                request.isNegotiable = JSON.getBoolean(body, "isNegotiable");
                
                Map<String, Object> response = itemService.updateItem(itemId, request, tokenData.userId);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid item ID");
            } catch (Exception e) {
                logger.error("Failed to update item", e);
                HTTP.sendError(exchange, 500, "Failed to update item");
            }
        };
    }
    
    /**
     * DELETE /api/v1/items/{id} - Delete item
     */
    public HttpHandler delete() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                String itemIdStr = HTTP.getPathParam(exchange, "id");
                if (itemIdStr == null) {
                    HTTP.sendError(exchange, 400, "Item ID is required");
                    return;
                }
                
                int itemId = Integer.parseInt(itemIdStr);
                Map<String, Object> response = itemService.deleteItem(itemId, tokenData.userId);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid item ID");
            } catch (Exception e) {
                logger.error("Failed to delete item", e);
                HTTP.sendError(exchange, 500, "Failed to delete item");
            }
        };
    }
    
    /**
     * GET /api/v1/items - List all items
     */
    public HttpHandler list() {
        return exchange -> {
            try {
                int page = Integer.parseInt(HTTP.getQueryParam(exchange, "page", "1"));
                int pageSize = Integer.parseInt(HTTP.getQueryParam(exchange, "pageSize", "20"));
                
                // Limit page size
                if (pageSize > 100) pageSize = 100;
                if (pageSize < 1) pageSize = 20;
                if (page < 1) page = 1;
                
                Map<String, Object> response = itemService.listItems(page, pageSize);
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to list items", e);
                HTTP.sendError(exchange, 500, "Failed to list items");
            }
        };
    }
    
    /**
     * GET /api/v1/items/seller/{sellerId} - List items by seller
     */
    public HttpHandler listBySeller() {
        return exchange -> {
            try {
                String sellerIdStr = HTTP.getPathParam(exchange, "sellerId");
                if (sellerIdStr == null) {
                    HTTP.sendError(exchange, 400, "Seller ID is required");
                    return;
                }
                
                int sellerId = Integer.parseInt(sellerIdStr);
                int page = Integer.parseInt(HTTP.getQueryParam(exchange, "page", "1"));
                int pageSize = Integer.parseInt(HTTP.getQueryParam(exchange, "pageSize", "20"));
                
                if (pageSize > 100) pageSize = 100;
                if (pageSize < 1) pageSize = 20;
                if (page < 1) page = 1;
                
                Map<String, Object> response = itemService.listItemsBySeller(sellerId, page, pageSize);
                HTTP.sendJson(exchange, 200, response);
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid seller ID");
            } catch (Exception e) {
                logger.error("Failed to list items by seller", e);
                HTTP.sendError(exchange, 500, "Failed to list items by seller");
            }
        };
    }
    
    /**
     * GET /api/v1/items/category/{categoryId} - List items by category
     */
    public HttpHandler listByCategory() {
        return exchange -> {
            try {
                String categoryIdStr = HTTP.getPathParam(exchange, "categoryId");
                if (categoryIdStr == null) {
                    HTTP.sendError(exchange, 400, "Category ID is required");
                    return;
                }
                
                int categoryId = Integer.parseInt(categoryIdStr);
                int page = Integer.parseInt(HTTP.getQueryParam(exchange, "page", "1"));
                int pageSize = Integer.parseInt(HTTP.getQueryParam(exchange, "pageSize", "20"));
                
                if (pageSize > 100) pageSize = 100;
                if (pageSize < 1) pageSize = 20;
                if (page < 1) page = 1;
                
                Map<String, Object> response = itemService.listItemsByCategory(categoryId, page, pageSize);
                HTTP.sendJson(exchange, 200, response);
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid category ID");
            } catch (Exception e) {
                logger.error("Failed to list items by category", e);
                HTTP.sendError(exchange, 500, "Failed to list items by category");
            }
        };
    }
    
    /**
     * GET /api/v1/items/search - Search items
     */
    public HttpHandler search() {
        return exchange -> {
            try {
                String query = HTTP.getQueryParam(exchange, "q");
                if (query == null || query.trim().isEmpty()) {
                    HTTP.sendError(exchange, 400, "Search query is required");
                    return;
                }
                
                int page = Integer.parseInt(HTTP.getQueryParam(exchange, "page", "1"));
                int pageSize = Integer.parseInt(HTTP.getQueryParam(exchange, "pageSize", "20"));
                
                if (pageSize > 100) pageSize = 100;
                if (pageSize < 1) pageSize = 20;
                if (page < 1) page = 1;
                
                Map<String, Object> response = itemService.searchItems(query, page, pageSize);
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to search items", e);
                HTTP.sendError(exchange, 500, "Failed to search items");
            }
        };
    }
    
    /**
     * POST /api/v1/items/{id}/images - Add image to item
     */
    public HttpHandler addImage() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                String itemIdStr = HTTP.getPathParam(exchange, "id");
                if (itemIdStr == null) {
                    HTTP.sendError(exchange, 400, "Item ID is required");
                    return;
                }
                
                int itemId = Integer.parseInt(itemIdStr);
                JsonObject body = HTTP.parseJsonBody(exchange);
                
                String imageUrl = JSON.getString(body, "imageUrl");
                if (imageUrl == null || imageUrl.trim().isEmpty()) {
                    HTTP.sendError(exchange, 400, "Image URL is required");
                    return;
                }
                
                Boolean isPrimary = JSON.getBoolean(body, "isPrimary");
                if (isPrimary == null) isPrimary = false;
                
                Map<String, Object> response = itemService.addImage(itemId, imageUrl, tokenData.userId, isPrimary);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 201, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid item ID");
            } catch (Exception e) {
                logger.error("Failed to add image", e);
                HTTP.sendError(exchange, 500, "Failed to add image");
            }
        };
    }
    
    /**
     * GET /api/v1/items/my - Get current user's items
     */
    public HttpHandler myItems() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                int page = Integer.parseInt(HTTP.getQueryParam(exchange, "page", "1"));
                int pageSize = Integer.parseInt(HTTP.getQueryParam(exchange, "pageSize", "20"));
                
                if (pageSize > 100) pageSize = 100;
                if (pageSize < 1) pageSize = 20;
                if (page < 1) page = 1;
                
                Map<String, Object> response = itemService.listItemsBySeller(tokenData.userId, page, pageSize);
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to get user items", e);
                HTTP.sendError(exchange, 500, "Failed to get user items");
            }
        };
    }
    
    /**
     * Authenticate request and extract token data
     */
    private AuthEngine.TokenData authenticateRequest(HttpServerExchange exchange) {
        String authHeader = exchange.getRequestHeaders().getFirst(Headers.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        
        String token = authHeader.substring(7);
        return authEngine.verifyToken(token);
    }
}
