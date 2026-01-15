package ke.co.looped.engines.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import ke.co.looped.config.AppConfig;
import ke.co.looped.core.Engine;
import ke.co.looped.core.EngineResult;
import ke.co.looped.util.Logger;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Authentication Engine
 * Handles JWT generation/validation, password hashing, and session management
 */
public class AuthEngine implements Engine {
    private static final Logger logger = Logger.getLogger(AuthEngine.class);
    private boolean initialized = false;
    private String jwtSecret;
    private long accessTokenExpiry;
    private long refreshTokenExpiry;
    private int bcryptRounds;
    private Algorithm jwtAlgorithm;
    private JWTVerifier jwtVerifier;
    private Map<String, SessionData> sessions = new HashMap<>();
    
    @Override
    public String getName() {
        return "AuthEngine";
    }
    
    @Override
    public boolean isAvailable() {
        return initialized;
    }
    
    @Override
    public EngineResult initialize() {
        try {
            logger.info("Initializing AuthEngine");
            
            // Load config
            jwtSecret = AppConfig.get("jwt.secret", "CHANGE_THIS_SECRET");
            accessTokenExpiry = AppConfig.getLong("jwt.expiry.access", 900); // 15 minutes
            refreshTokenExpiry = AppConfig.getLong("jwt.expiry.refresh", 604800); // 7 days
            bcryptRounds = AppConfig.getInt("security.bcrypt.rounds", 10);
            
            // Setup JWT
            jwtAlgorithm = Algorithm.HMAC256(jwtSecret);
            jwtVerifier = JWT.require(jwtAlgorithm)
                    .withIssuer("looped")
                    .build();
            
            if (AppConfig.isEncrypted("jwt.secret")) {
                logger.infoEncrypted("JWT secret: {}", "[ENCRYPTED]");
            } else {
                logger.infoSecure("JWT secret: {}", jwtSecret);
            }
            
            logger.info("Access token expiry: {} seconds", accessTokenExpiry);
            logger.info("Refresh token expiry: {} seconds", refreshTokenExpiry);
            logger.info("BCrypt rounds: {}", bcryptRounds);
            
            initialized = true;
            return EngineResult.success(null, "AuthEngine initialized");
        } catch (Exception e) {
            logger.error("Failed to initialize AuthEngine", e);
            return EngineResult.failure("AuthEngine initialization failed", e);
        }
    }
    
    @Override
    public void shutdown() {
        logger.info("Shutting down AuthEngine");
        sessions.clear();
        initialized = false;
    }
    
    /**
     * Hash a password using BCrypt
     */
    public String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(bcryptRounds));
    }
    
    /**
     * Verify a password against a hash
     */
    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            logger.error("Password verification failed", e);
            return false;
        }
    }
    
    /**
     * Generate access token (short-lived)
     */
    public String generateAccessToken(int userId, String email, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + (accessTokenExpiry * 1000));
        
        return JWT.create()
                .withIssuer("looped")
                .withSubject(String.valueOf(userId))
                .withClaim("email", email)
                .withClaim("role", role)
                .withClaim("type", "access")
                .withIssuedAt(now)
                .withExpiresAt(expiry)
                .sign(jwtAlgorithm);
    }
    
    /**
     * Generate refresh token (long-lived)
     */
    public String generateRefreshToken(int userId) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + (refreshTokenExpiry * 1000));
        String sessionId = UUID.randomUUID().toString();
        
        String token = JWT.create()
                .withIssuer("looped")
                .withSubject(String.valueOf(userId))
                .withClaim("type", "refresh")
                .withClaim("sessionId", sessionId)
                .withIssuedAt(now)
                .withExpiresAt(expiry)
                .sign(jwtAlgorithm);
        
        // Store session
        sessions.put(sessionId, new SessionData(userId, expiry));
        
        return token;
    }
    
    /**
     * Verify and decode JWT token
     */
    public TokenData verifyToken(String token) {
        try {
            DecodedJWT jwt = jwtVerifier.verify(token);
            
            int userId = Integer.parseInt(jwt.getSubject());
            String type = jwt.getClaim("type").asString();
            String email = jwt.getClaim("email").asString();
            String role = jwt.getClaim("role").asString();
            String sessionId = jwt.getClaim("sessionId").asString();
            
            // Check if refresh token session is still valid
            if ("refresh".equals(type) && sessionId != null) {
                SessionData session = sessions.get(sessionId);
                if (session == null || session.isExpired()) {
                    return null;
                }
            }
            
            return new TokenData(userId, email, role, type, sessionId);
        } catch (JWTVerificationException e) {
            logger.debug("Token verification failed: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Invalidate a refresh token session
     */
    public void invalidateSession(String sessionId) {
        if (sessionId != null) {
            sessions.remove(sessionId);
            logger.debug("Session invalidated: {}", sessionId);
        }
    }
    
    /**
     * Clean up expired sessions
     */
    public void cleanupExpiredSessions() {
        Date now = new Date();
        int removed = (int) sessions.entrySet().stream()
                .filter(entry -> entry.getValue().isExpired())
                .count();
        
        sessions.entrySet().removeIf(entry -> entry.getValue().isExpired());
        
        if (removed > 0) {
            logger.debug("Cleaned up {} expired sessions", removed);
        }
    }
    
    /**
     * Session data
     */
    private static class SessionData {
        final int userId;
        final Date expiry;
        
        SessionData(int userId, Date expiry) {
            this.userId = userId;
            this.expiry = expiry;
        }
        
        boolean isExpired() {
            return new Date().after(expiry);
        }
    }
    
    /**
     * Token data
     */
    public static class TokenData {
        public final int userId;
        public final String email;
        public final String role;
        public final String type;
        public final String sessionId;
        
        public TokenData(int userId, String email, String role, String type, String sessionId) {
            this.userId = userId;
            this.email = email;
            this.role = role;
            this.type = type;
            this.sessionId = sessionId;
        }
    }
}
