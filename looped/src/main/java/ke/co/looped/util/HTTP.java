package ke.co.looped.util;

import io.undertow.server.HttpServerExchange;
import io.undertow.util.Headers;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * HTTP utility methods for Undertow
 */
public class HTTP {
    
    /**
     * Send JSON response
     */
    public static void sendJson(HttpServerExchange exchange, int statusCode, Object data) {
        exchange.setStatusCode(statusCode);
        exchange.getResponseHeaders().put(Headers.CONTENT_TYPE, "application/json");
        exchange.getResponseSender().send(JSON.toJsonCompact(data));
    }
    
    /**
     * Send success response
     */
    public static void sendSuccess(HttpServerExchange exchange, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", true);
        response.put("data", data);
        response.put("error", null);
        sendJson(exchange, 200, response);
    }
    
    /**
     * Send success response with message
     */
    public static void sendSuccess(HttpServerExchange exchange, Object data, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", true);
        response.put("message", message);
        response.put("data", data);
        response.put("error", null);
        sendJson(exchange, 200, response);
    }
    
    /**
     * Send error response
     */
    public static void sendError(HttpServerExchange exchange, int statusCode, String error) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", false);
        response.put("message", error);
        response.put("data", null);
        response.put("error", error);
        sendJson(exchange, statusCode, response);
    }
    
    /**
     * Send validation error response
     */
    public static void sendValidationError(HttpServerExchange exchange, Map<String, String> errors) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", false);
        response.put("message", "Validation failed");
        response.put("data", null);
        response.put("errors", errors);
        sendJson(exchange, 400, response);
    }
    
    /**
     * Read request body as string
     */
    public static String readBody(HttpServerExchange exchange) {
        try {
            exchange.startBlocking();
            return new BufferedReader(
                new InputStreamReader(exchange.getInputStream(), StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Parse request body as JSON
     */
    public static <T> T readJsonBody(HttpServerExchange exchange, Class<T> classOfT) {
        String body = readBody(exchange);
        if (body == null || body.trim().isEmpty()) {
            return null;
        }
        return JSON.fromJson(body, classOfT);
    }
    
    /**
     * Parse request body as JsonObject
     */
    public static com.google.gson.JsonObject parseJsonBody(HttpServerExchange exchange) {
        String body = readBody(exchange);
        if (body == null || body.trim().isEmpty()) {
            return new com.google.gson.JsonObject();
        }
        return com.google.gson.JsonParser.parseString(body).getAsJsonObject();
    }
    
    /**
     * Get query parameter
     */
    public static String getQueryParam(HttpServerExchange exchange, String name) {
        var params = exchange.getQueryParameters().get(name);
        return params != null && !params.isEmpty() ? params.getFirst() : null;
    }
    
    /**
     * Get query parameter with default value
     */
    public static String getQueryParam(HttpServerExchange exchange, String name, String defaultValue) {
        String value = getQueryParam(exchange, name);
        return value != null ? value : defaultValue;
    }
    
    /**
     * Get path parameter (from URL pattern like /items/{id})
     */
    public static String getPathParam(HttpServerExchange exchange, String name) {
        return exchange.getAttachment(io.undertow.util.PathTemplateMatch.ATTACHMENT_KEY)
                .getParameters()
                .get(name);
    }
    
    /**
     * Get client IP address
     */
    public static String getClientIP(HttpServerExchange exchange) {
        String forwarded = exchange.getRequestHeaders().getFirst("X-Forwarded-For");
        if (forwarded != null && !forwarded.isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        return exchange.getSourceAddress().getAddress().getHostAddress();
    }
    
    /**
     * Get user agent
     */
    public static String getUserAgent(HttpServerExchange exchange) {
        return exchange.getRequestHeaders().getFirst(Headers.USER_AGENT);
    }
}
