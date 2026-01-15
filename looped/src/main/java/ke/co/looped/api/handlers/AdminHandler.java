package ke.co.looped.api.handlers;

import com.google.gson.JsonObject;
import io.undertow.server.HttpHandler;
import io.undertow.util.Headers;
import ke.co.looped.engines.analytics.AnalyticsEngine;
import ke.co.looped.engines.auth.AuthEngine;
import ke.co.looped.engines.config.ConfigEngine;
import ke.co.looped.util.HTTP;
import ke.co.looped.util.JSON;
import ke.co.looped.util.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * Admin Handler
 * Handles admin operations, analytics, and configuration
 */
public class AdminHandler {
    private static final Logger logger = Logger.getLogger(AdminHandler.class);
    private final AuthEngine authEngine;
    private final ConfigEngine configEngine;
    private final AnalyticsEngine analyticsEngine;
    
    public AdminHandler(AuthEngine authEngine, ConfigEngine configEngine, AnalyticsEngine analyticsEngine) {
        this.authEngine = authEngine;
        this.configEngine = configEngine;
        this.analyticsEngine = analyticsEngine;
    }
    
    /**
     * GET /api/v1/admin/dashboard - Get dashboard overview
     */
    public HttpHandler dashboard() {
        return exchange -> {
            try {
                // Authenticate admin
                if (!authenticateAdmin(exchange)) {
                    HTTP.sendError(exchange, 403, "Admin access required");
                    return;
                }
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("overview", analyticsEngine.getMarketplaceOverview());
                response.put("salesTrends", analyticsEngine.getSalesTrends());
                response.put("topSellers", analyticsEngine.getSellerPerformance(10));
                response.put("popularItems", analyticsEngine.getPopularItems(10));
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to get dashboard", e);
                HTTP.sendError(exchange, 500, "Failed to get dashboard");
            }
        };
    }
    
    /**
     * GET /api/v1/admin/analytics/sellers - Get seller analytics
     */
    public HttpHandler sellerAnalytics() {
        return exchange -> {
            try {
                // Authenticate admin
                if (!authenticateAdmin(exchange)) {
                    HTTP.sendError(exchange, 403, "Admin access required");
                    return;
                }
                
                int limit = Integer.parseInt(HTTP.getQueryParam(exchange, "limit", "50"));
                if (limit > 200) limit = 200;
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("sellers", analyticsEngine.getSellerPerformance(limit));
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to get seller analytics", e);
                HTTP.sendError(exchange, 500, "Failed to get seller analytics");
            }
        };
    }
    
    /**
     * GET /api/v1/admin/analytics/inactive-sellers - Get inactive sellers
     */
    public HttpHandler inactiveSellers() {
        return exchange -> {
            try {
                // Authenticate admin
                if (!authenticateAdmin(exchange)) {
                    HTTP.sendError(exchange, 403, "Admin access required");
                    return;
                }
                
                int days = Integer.parseInt(HTTP.getQueryParam(exchange, "days", "30"));
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("inactiveSellers", analyticsEngine.getInactiveSellers(days));
                response.put("daysInactive", days);
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to get inactive sellers", e);
                HTTP.sendError(exchange, 500, "Failed to get inactive sellers");
            }
        };
    }
    
    /**
     * GET /api/v1/admin/analytics/categories - Get category performance
     */
    public HttpHandler categoryAnalytics() {
        return exchange -> {
            try {
                // Authenticate admin
                if (!authenticateAdmin(exchange)) {
                    HTTP.sendError(exchange, 403, "Admin access required");
                    return;
                }
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("categories", analyticsEngine.getCategoryPerformance());
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to get category analytics", e);
                HTTP.sendError(exchange, 500, "Failed to get category analytics");
            }
        };
    }
    
    /**
     * GET /api/v1/admin/config - Get all configurations
     */
    public HttpHandler getConfig() {
        return exchange -> {
            try {
                // Authenticate admin
                if (!authenticateAdmin(exchange)) {
                    HTTP.sendError(exchange, 403, "Admin access required");
                    return;
                }
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("changeableConfigs", configEngine.getChangeableConfigs());
                response.put("runtimeOverrides", configEngine.getRuntimeOverrides());
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to get config", e);
                HTTP.sendError(exchange, 500, "Failed to get config");
            }
        };
    }
    
    /**
     * GET /api/v1/admin/config/{key} - Get specific configuration
     */
    public HttpHandler getConfigValue() {
        return exchange -> {
            try {
                // Authenticate admin
                if (!authenticateAdmin(exchange)) {
                    HTTP.sendError(exchange, 403, "Admin access required");
                    return;
                }
                
                String key = HTTP.getPathParam(exchange, "key");
                if (key == null) {
                    HTTP.sendError(exchange, 400, "Config key is required");
                    return;
                }
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("key", key);
                response.put("value", configEngine.get(key));
                response.put("changeable", configEngine.isChangeable(key));
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to get config value", e);
                HTTP.sendError(exchange, 500, "Failed to get config value");
            }
        };
    }
    
    /**
     * PUT /api/v1/admin/config/{key} - Update configuration
     */
    public HttpHandler updateConfig() {
        return exchange -> {
            try {
                // Authenticate admin
                if (!authenticateAdmin(exchange)) {
                    HTTP.sendError(exchange, 403, "Admin access required");
                    return;
                }
                
                String key = HTTP.getPathParam(exchange, "key");
                if (key == null) {
                    HTTP.sendError(exchange, 400, "Config key is required");
                    return;
                }
                
                JsonObject body = HTTP.parseJsonBody(exchange);
                String value = JSON.getString(body, "value");
                
                if (value == null) {
                    HTTP.sendError(exchange, 400, "Config value is required");
                    return;
                }
                
                boolean updated = configEngine.update(key, value);
                
                Map<String, Object> response = new HashMap<>();
                if (updated) {
                    response.put("success", true);
                    response.put("message", "Configuration updated successfully");
                    response.put("key", key);
                    response.put("value", value);
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    response.put("success", false);
                    response.put("message", "Configuration cannot be changed at runtime");
                    response.put("key", key);
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (Exception e) {
                logger.error("Failed to update config", e);
                HTTP.sendError(exchange, 500, "Failed to update config");
            }
        };
    }
    
    /**
     * DELETE /api/v1/admin/config/{key} - Reset configuration to default
     */
    public HttpHandler resetConfig() {
        return exchange -> {
            try {
                // Authenticate admin
                if (!authenticateAdmin(exchange)) {
                    HTTP.sendError(exchange, 403, "Admin access required");
                    return;
                }
                
                String key = HTTP.getPathParam(exchange, "key");
                if (key == null) {
                    HTTP.sendError(exchange, 400, "Config key is required");
                    return;
                }
                
                boolean reset = configEngine.reset(key);
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", reset);
                response.put("message", reset ? "Configuration reset to default" : "No override to reset");
                response.put("key", key);
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to reset config", e);
                HTTP.sendError(exchange, 500, "Failed to reset config");
            }
        };
    }
    
    /**
     * POST /api/v1/admin/config/reset-all - Reset all configurations
     */
    public HttpHandler resetAllConfig() {
        return exchange -> {
            try {
                // Authenticate admin
                if (!authenticateAdmin(exchange)) {
                    HTTP.sendError(exchange, 403, "Admin access required");
                    return;
                }
                
                configEngine.resetAll();
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "All configurations reset to defaults");
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to reset all config", e);
                HTTP.sendError(exchange, 500, "Failed to reset all config");
            }
        };
    }
    
    /**
     * Authenticate admin user
     */
    private boolean authenticateAdmin(io.undertow.server.HttpServerExchange exchange) {
        String authHeader = exchange.getRequestHeaders().getFirst(Headers.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return false;
        }
        
        String token = authHeader.substring(7);
        AuthEngine.TokenData tokenData = authEngine.verifyToken(token);
        
        if (tokenData == null) {
            return false;
        }
        
        // Check if user is admin
        return "admin".equalsIgnoreCase(tokenData.role);
    }
}
