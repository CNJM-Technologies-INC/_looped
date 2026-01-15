package ke.co.looped.api.handlers;

import com.google.gson.JsonObject;
import io.undertow.server.HttpHandler;
import io.undertow.server.HttpServerExchange;
import io.undertow.util.Headers;
import ke.co.looped.domain.users.UserService;
import ke.co.looped.engines.auth.AuthEngine;
import ke.co.looped.util.HTTP;
import ke.co.looped.util.JSON;
import ke.co.looped.util.Logger;

import java.util.Map;

/**
 * Authentication Handler
 * Handles registration, login, logout, and verification endpoints
 */
public class AuthHandler {
    private static final Logger logger = Logger.getLogger(AuthHandler.class);
    private final UserService userService;
    
    public AuthHandler(UserService userService) {
        this.userService = userService;
    }
    
    /**
     * POST /api/v1/auth/register
     */
    public HttpHandler register() {
        return exchange -> {
            try {
                JsonObject body = HTTP.parseJsonBody(exchange);
                
                UserService.RegisterRequest request = new UserService.RegisterRequest();
                request.firstName = JSON.getString(body, "firstName");
                request.middleName = JSON.getString(body, "middleName");
                request.lastName = JSON.getString(body, "lastName");
                request.username = JSON.getString(body, "username");
                request.email = JSON.getString(body, "email");
                request.password = JSON.getString(body, "password");
                request.phoneNumber = JSON.getString(body, "phoneNumber");
                request.gender = JSON.getString(body, "gender");
                
                String dobStr = JSON.getString(body, "dateOfBirth");
                if (dobStr != null && !dobStr.isEmpty()) {
                    request.dateOfBirth = java.sql.Date.valueOf(dobStr);
                }
                
                Map<String, Object> response = userService.register(request);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 201, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (Exception e) {
                logger.error("Registration failed", e);
                HTTP.sendError(exchange, 500, "Registration failed");
            }
        };
    }
    
    /**
     * POST /api/v1/auth/login
     */
    public HttpHandler login() {
        return exchange -> {
            try {
                JsonObject body = HTTP.parseJsonBody(exchange);
                
                String email = JSON.getString(body, "email");
                String password = JSON.getString(body, "password");
                
                if (email == null || password == null) {
                    HTTP.sendError(exchange, 400, "Email and password are required");
                    return;
                }
                
                Map<String, Object> response = userService.login(email, password);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 401, response);
                }
                
            } catch (Exception e) {
                logger.error("Login failed", e);
                HTTP.sendError(exchange, 500, "Login failed");
            }
        };
    }
    
    /**
     * POST /api/v1/auth/refresh
     */
    public HttpHandler refresh() {
        return exchange -> {
            try {
                JsonObject body = HTTP.parseJsonBody(exchange);
                String refreshToken = JSON.getString(body, "refreshToken");
                
                if (refreshToken == null) {
                    HTTP.sendError(exchange, 400, "Refresh token is required");
                    return;
                }
                
                Map<String, Object> response = userService.refreshToken(refreshToken);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 401, response);
                }
                
            } catch (Exception e) {
                logger.error("Token refresh failed", e);
                HTTP.sendError(exchange, 500, "Token refresh failed");
            }
        };
    }
    
    /**
     * POST /api/v1/auth/logout
     */
    public HttpHandler logout() {
        return exchange -> {
            try {
                JsonObject body = HTTP.parseJsonBody(exchange);
                String refreshToken = JSON.getString(body, "refreshToken");
                
                Map<String, Object> response = userService.logout(refreshToken);
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Logout failed", e);
                HTTP.sendError(exchange, 500, "Logout failed");
            }
        };
    }
    
    /**
     * POST /api/v1/auth/verify-email
     */
    public HttpHandler verifyEmail() {
        return exchange -> {
            try {
                JsonObject body = HTTP.parseJsonBody(exchange);
                String token = JSON.getString(body, "token");
                
                if (token == null) {
                    HTTP.sendError(exchange, 400, "Verification token is required");
                    return;
                }
                
                Map<String, Object> response = userService.verifyEmail(token);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (Exception e) {
                logger.error("Email verification failed", e);
                HTTP.sendError(exchange, 500, "Email verification failed");
            }
        };
    }
    
    /**
     * POST /api/v1/auth/request-phone-verification
     */
    public HttpHandler requestPhoneVerification() {
        return exchange -> {
            try {
                // Extract user ID from JWT token
                String authHeader = exchange.getRequestHeaders().getFirst(Headers.AUTHORIZATION);
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                String token = authHeader.substring(7);
                AuthEngine authEngine = (AuthEngine) ke.co.looped.core.EngineRegistry.get("AuthEngine");
                AuthEngine.TokenData tokenData = authEngine.verifyToken(token);
                
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Invalid token");
                    return;
                }
                
                Map<String, Object> response = userService.requestPhoneVerification(tokenData.userId);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (Exception e) {
                logger.error("Phone verification request failed", e);
                HTTP.sendError(exchange, 500, "Phone verification request failed");
            }
        };
    }
    
    /**
     * POST /api/v1/auth/verify-phone
     */
    public HttpHandler verifyPhone() {
        return exchange -> {
            try {
                // Extract user ID from JWT token
                String authHeader = exchange.getRequestHeaders().getFirst(Headers.AUTHORIZATION);
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    HTTP.sendError(exchange, 401, "Unauthorized");
                    return;
                }
                
                String token = authHeader.substring(7);
                AuthEngine authEngine = (AuthEngine) ke.co.looped.core.EngineRegistry.get("AuthEngine");
                AuthEngine.TokenData tokenData = authEngine.verifyToken(token);
                
                if (tokenData == null) {
                    HTTP.sendError(exchange, 401, "Invalid token");
                    return;
                }
                
                JsonObject body = HTTP.parseJsonBody(exchange);
                String code = JSON.getString(body, "code");
                
                if (code == null) {
                    HTTP.sendError(exchange, 400, "Verification code is required");
                    return;
                }
                
                Map<String, Object> response = userService.verifyPhone(tokenData.userId, code);
                
                if ((Boolean) response.get("success")) {
                    HTTP.sendJson(exchange, 200, response);
                } else {
                    HTTP.sendJson(exchange, 400, response);
                }
                
            } catch (Exception e) {
                logger.error("Phone verification failed", e);
                HTTP.sendError(exchange, 500, "Phone verification failed");
            }
        };
    }
}
