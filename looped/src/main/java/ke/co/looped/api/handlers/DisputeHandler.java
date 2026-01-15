package ke.co.looped.api.handlers;

import com.google.gson.JsonObject;
import io.undertow.server.HttpHandler;
import io.undertow.util.Headers;
import ke.co.looped.domain.disputes.DisputeService;
import ke.co.looped.engines.auth.AuthEngine;
import ke.co.looped.util.HTTP;
import ke.co.looped.util.JSON;
import ke.co.looped.util.Logger;

import java.util.Map;

/**
 * Dispute Handler
 * Handles dispute management and evidence submission
 */
public class DisputeHandler {
    private static final Logger logger = Logger.getLogger(DisputeHandler.class);
    private final DisputeService disputeService;
    private final AuthEngine authEngine;
    
    public DisputeHandler(DisputeService disputeService, AuthEngine authEngine) {
        this.disputeService = disputeService;
        this.authEngine = authEngine;
    }
    
    /**
     * POST /api/v1/disputes - Raise dispute
     */
    public HttpHandler raise() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                JsonObject body = HTTP.parseJsonBody(exchange);
                Integer saleId = JSON.getInt(body, "saleId");
                String reason = JSON.getString(body, "reason");
                String description = JSON.getString(body, "description");
                
                if (saleId == null) {
                    HTTP.sendError(exchange, 400, "Sale ID is required");
                    return;
                }
                
                Map<String, Object> response = disputeService.raiseDispute(saleId, tokenData.userId, reason, description);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 201, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (Exception e) {
                logger.error("Failed to raise dispute", e);
                HTTP.sendError(exchange, 500, "Failed to raise dispute");
            }
        };
    }
    
    /**
     * GET /api/v1/disputes/{id} - Get dispute by ID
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
                
                String disputeIdStr = HTTP.getPathParam(exchange, "id");
                if (disputeIdStr == null) {
                    HTTP.sendError(exchange, 400, "Dispute ID is required");
                    return;
                }
                
                int disputeId = Integer.parseInt(disputeIdStr);
                Map<String, Object> response = disputeService.getDispute(disputeId, tokenData.userId);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 403, response);
                }
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid dispute ID");
            } catch (Exception e) {
                logger.error("Failed to get dispute", e);
                HTTP.sendError(exchange, 500, "Failed to get dispute");
            }
        };
    }
    
    /**
     * POST /api/v1/disputes/{id}/evidence - Add evidence
     */
    public HttpHandler addEvidence() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                String disputeIdStr = HTTP.getPathParam(exchange, "id");
                if (disputeIdStr == null) {
                    HTTP.sendError(exchange, 400, "Dispute ID is required");
                    return;
                }
                
                int disputeId = Integer.parseInt(disputeIdStr);
                JsonObject body = HTTP.parseJsonBody(exchange);
                
                String evidenceType = JSON.getString(body, "evidenceType");
                String evidenceUrl = JSON.getString(body, "evidenceUrl");
                String description = JSON.getString(body, "description");
                
                Map<String, Object> response = disputeService.addEvidence(
                    disputeId, tokenData.userId, evidenceType, evidenceUrl, description
                );
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 201, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid dispute ID");
            } catch (Exception e) {
                logger.error("Failed to add evidence", e);
                HTTP.sendError(exchange, 500, "Failed to add evidence");
            }
        };
    }
    
    /**
     * POST /api/v1/disputes/{id}/resolve - Resolve dispute
     */
    public HttpHandler resolve() {
        return exchange -> {
            try {
                // Authenticate user
                AuthEngine.TokenData tokenData = authenticateRequest(exchange);
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                String disputeIdStr = HTTP.getPathParam(exchange, "id");
                if (disputeIdStr == null) {
                    HTTP.sendError(exchange, 400, "Dispute ID is required");
                    return;
                }
                
                int disputeId = Integer.parseInt(disputeIdStr);
                JsonObject body = HTTP.parseJsonBody(exchange);
                
                String resolution = JSON.getString(body, "resolution");
                String action = JSON.getString(body, "action"); // "refund" or "release"
                
                if (resolution == null || resolution.trim().isEmpty()) {
                    HTTP.sendError(exchange, 400, "Resolution is required");
                    return;
                }
                
                Map<String, Object> response = disputeService.resolveDispute(
                    disputeId, tokenData.userId, resolution, action
                );
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid dispute ID");
            } catch (Exception e) {
                logger.error("Failed to resolve dispute", e);
                HTTP.sendError(exchange, 500, "Failed to resolve dispute");
            }
        };
    }
    
    /**
     * GET /api/v1/disputes/my - Get user's disputes
     */
    public HttpHandler myDisputes() {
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
                
                Map<String, Object> response = disputeService.getUserDisputes(tokenData.userId, page, pageSize);
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to get disputes", e);
                HTTP.sendError(exchange, 500, "Failed to get disputes");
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
