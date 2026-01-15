package ke.co.looped.api.handlers;

import com.google.gson.JsonObject;
import io.undertow.server.HttpHandler;
import io.undertow.util.Headers;
import ke.co.looped.domain.sales.SaleService;
import ke.co.looped.engines.auth.AuthEngine;
import ke.co.looped.util.HTTP;
import ke.co.looped.util.JSON;
import ke.co.looped.util.Logger;

import java.util.Map;

/**
 * Sale Handler
 * Handles sale/checkout operations and escrow management
 */
public class SaleHandler {
    private static final Logger logger = Logger.getLogger(SaleHandler.class);
    private final SaleService saleService;
    private final AuthEngine authEngine;
    
    public SaleHandler(SaleService saleService, AuthEngine authEngine) {
        this.saleService = saleService;
        this.authEngine = authEngine;
    }
    
    /**
     * POST /api/v1/sales/checkout - Initiate sale (checkout)
     */
    public HttpHandler checkout() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                JsonObject body = HTTP.parseJsonBody(exchange);
                Integer itemId = JSON.getInt(body, "itemId");
                
                if (itemId == null) {
                    HTTP.sendError(exchange, 400, "Item ID is required");
                    return;
                }
                
                Map<String, Object> response = saleService.initiateSale(itemId, tokenData.userId);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 201, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (Exception e) {
                logger.error("Checkout failed", e);
                HTTP.sendError(exchange, 500, "Checkout failed");
            }
        };
    }
    
    /**
     * GET /api/v1/sales/{id} - Get sale by ID
     */
    public HttpHandler getById() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                String saleIdStr = HTTP.getPathParam(exchange, "id");
                if (saleIdStr == null) {
                    HTTP.sendError(exchange, 400, "Sale ID is required");
                    return;
                }
                
                int saleId = Integer.parseInt(saleIdStr);
                Map<String, Object> response = saleService.getSale(saleId, tokenData.userId);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 403, response);
                }
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid sale ID");
            } catch (Exception e) {
                logger.error("Failed to get sale", e);
                HTTP.sendError(exchange, 500, "Failed to get sale");
            }
        };
    }
    
    /**
     * POST /api/v1/sales/{id}/ship - Mark sale as shipped (seller)
     */
    public HttpHandler markShipped() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                String saleIdStr = HTTP.getPathParam(exchange, "id");
                if (saleIdStr == null) {
                    HTTP.sendError(exchange, 400, "Sale ID is required");
                    return;
                }
                
                int saleId = Integer.parseInt(saleIdStr);
                Map<String, Object> response = saleService.markShipped(saleId, tokenData.userId);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid sale ID");
            } catch (Exception e) {
                logger.error("Failed to mark as shipped", e);
                HTTP.sendError(exchange, 500, "Failed to mark as shipped");
            }
        };
    }
    
    /**
     * POST /api/v1/sales/{id}/confirm-delivery - Confirm delivery (buyer)
     */
    public HttpHandler confirmDelivery() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                String saleIdStr = HTTP.getPathParam(exchange, "id");
                if (saleIdStr == null) {
                    HTTP.sendError(exchange, 400, "Sale ID is required");
                    return;
                }
                
                int saleId = Integer.parseInt(saleIdStr);
                Map<String, Object> response = saleService.confirmDelivery(saleId, tokenData.userId);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid sale ID");
            } catch (Exception e) {
                logger.error("Failed to confirm delivery", e);
                HTTP.sendError(exchange, 500, "Failed to confirm delivery");
            }
        };
    }
    
    /**
     * POST /api/v1/sales/{id}/cancel - Cancel sale
     */
    public HttpHandler cancel() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                String saleIdStr = HTTP.getPathParam(exchange, "id");
                if (saleIdStr == null) {
                    HTTP.sendError(exchange, 400, "Sale ID is required");
                    return;
                }
                
                JsonObject body = HTTP.parseJsonBody(exchange);
                String reason = JSON.getString(body, "reason");
                
                if (reason == null || reason.trim().isEmpty()) {
                    reason = "Cancelled by user";
                }
                
                int saleId = Integer.parseInt(saleIdStr);
                Map<String, Object> response = saleService.cancelSale(saleId, tokenData.userId, reason);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid sale ID");
            } catch (Exception e) {
                logger.error("Failed to cancel sale", e);
                HTTP.sendError(exchange, 500, "Failed to cancel sale");
            }
        };
    }
    
    /**
     * GET /api/v1/sales/purchases - Get buyer's purchases
     */
    public HttpHandler getPurchases() {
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
                
                Map<String, Object> response = saleService.getBuyerPurchases(tokenData.userId, page, pageSize);
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to get purchases", e);
                HTTP.sendError(exchange, 500, "Failed to get purchases");
            }
        };
    }
    
    /**
     * GET /api/v1/sales/sales - Get seller's sales
     */
    public HttpHandler getSales() {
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
                
                Map<String, Object> response = saleService.getSellerSales(tokenData.userId, page, pageSize);
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to get sales", e);
                HTTP.sendError(exchange, 500, "Failed to get sales");
            }
        };
    }
    
    /**
     * Authenticate request and extract token data
     */
    private AuthEngine.TokenData authenticateRequest(io.undertow.server.HttpServerExchange exchange) {
        String authHeader = exchange.getRequestHeaders().getFirst(Headers.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        
        String token = authHeader.substring(7);
        return authEngine.verifyToken(token);
    }
}
