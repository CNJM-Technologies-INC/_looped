package ke.co.looped.engines.config;

import ke.co.looped.config.AppConfig;
import ke.co.looped.core.Engine;
import ke.co.looped.core.EngineResult;
import ke.co.looped.util.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Config Engine - Runtime configuration management
 * Allows updating configuration without restart
 */
public class ConfigEngine implements Engine {
    private static final Logger logger = Logger.getLogger(ConfigEngine.class);
    private boolean initialized = false;
    
    // Runtime overrides (takes precedence over XML config)
    private final Map<String, String> runtimeConfig = new ConcurrentHashMap<>();
    
    // Track which configs can be changed at runtime
    private final Map<String, Boolean> changeableConfigs = new ConcurrentHashMap<>();
    
    @Override
    public String getName() {
        return "ConfigEngine";
    }
    
    @Override
    public boolean isAvailable() {
        return initialized;
    }
    
    @Override
    public EngineResult initialize() {
        try {
            logger.info("Initializing ConfigEngine");
            
            // Define which configs can be changed at runtime
            defineChangeableConfigs();
            
            initialized = true;
            return EngineResult.success(null, "ConfigEngine initialized");
        } catch (Exception e) {
            logger.error("Failed to initialize ConfigEngine", e);
            return EngineResult.failure("ConfigEngine initialization failed", e);
        }
    }
    
    @Override
    public void shutdown() {
        logger.info("Shutting down ConfigEngine");
        runtimeConfig.clear();
        initialized = false;
    }
    
    /**
     * Define which configurations can be changed at runtime
     */
    private void defineChangeableConfigs() {
        // Server configs (requires restart)
        changeableConfigs.put("server.host", false);
        changeableConfigs.put("server.port", false);
        
        // Database configs (requires restart)
        changeableConfigs.put("database.host", false);
        changeableConfigs.put("database.port", false);
        changeableConfigs.put("database.name", false);
        changeableConfigs.put("database.user", false);
        changeableConfigs.put("database.password", false);
        
        // JWT configs (changeable)
        changeableConfigs.put("jwt.expiry.access", true);
        changeableConfigs.put("jwt.expiry.refresh", true);
        
        // Email configs (changeable)
        changeableConfigs.put("email.enabled", true);
        changeableConfigs.put("email.smtp.from", true);
        
        // SMS configs (changeable)
        changeableConfigs.put("sms.enabled", true);
        
        // WhatsApp configs (changeable)
        changeableConfigs.put("whatsapp.admin.phone", true);
        
        // Upload configs (changeable)
        changeableConfigs.put("upload.maxSize", true);
        changeableConfigs.put("upload.allowedTypes", true);
        
        // Security configs (changeable)
        changeableConfigs.put("security.rateLimit.enabled", true);
        changeableConfigs.put("security.rateLimit.requests", true);
        changeableConfigs.put("security.rateLimit.windowSeconds", true);
        
        // CORS configs (changeable)
        changeableConfigs.put("cors.enabled", true);
        changeableConfigs.put("cors.allowedOrigins", true);
        
        // App configs (changeable)
        changeableConfigs.put("app.baseUrl", true);
        
        logger.info("Defined {} changeable configurations", 
            changeableConfigs.values().stream().filter(v -> v).count());
    }
    
    /**
     * Get configuration value (checks runtime overrides first)
     */
    public String get(String key) {
        // Check runtime override first
        if (runtimeConfig.containsKey(key)) {
            return runtimeConfig.get(key);
        }
        // Fall back to XML config
        return AppConfig.get(key);
    }
    
    /**
     * Get configuration value with default
     */
    public String get(String key, String defaultValue) {
        String value = get(key);
        return value != null ? value : defaultValue;
    }
    
    /**
     * Update configuration at runtime
     */
    public boolean update(String key, String value) {
        if (!isChangeable(key)) {
            logger.warn("Configuration {} cannot be changed at runtime", key);
            return false;
        }
        
        String oldValue = get(key);
        runtimeConfig.put(key, value);
        
        logger.info("Configuration updated: {} = {} (was: {})", key, value, oldValue);
        return true;
    }
    
    /**
     * Check if configuration can be changed at runtime
     */
    public boolean isChangeable(String key) {
        return changeableConfigs.getOrDefault(key, false);
    }
    
    /**
     * Get all runtime overrides
     */
    public Map<String, String> getRuntimeOverrides() {
        return new HashMap<>(runtimeConfig);
    }
    
    /**
     * Get all changeable configurations
     */
    public Map<String, Boolean> getChangeableConfigs() {
        return new HashMap<>(changeableConfigs);
    }
    
    /**
     * Reset runtime override
     */
    public boolean reset(String key) {
        if (runtimeConfig.remove(key) != null) {
            logger.info("Configuration reset to default: {}", key);
            return true;
        }
        return false;
    }
    
    /**
     * Reset all runtime overrides
     */
    public void resetAll() {
        int count = runtimeConfig.size();
        runtimeConfig.clear();
        logger.info("Reset {} runtime configuration overrides", count);
    }
}
