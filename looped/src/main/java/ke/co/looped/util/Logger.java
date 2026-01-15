package ke.co.looped.util;

import ke.co.looped.engines.logging.LoggingEngine;

/**
 * Custom logger wrapper with support for encrypted values
 */
public class Logger {
    private final String name;
    private final LoggingEngine engine;
    
    private Logger(Class<?> clazz) {
        this.name = clazz.getName();
        this.engine = LoggingEngine.getInstance();
    }
    
    private Logger(String name) {
        this.name = name;
        this.engine = LoggingEngine.getInstance();
    }
    
    /**
     * Get logger for class
     */
    public static Logger getLogger(Class<?> clazz) {
        return new Logger(clazz);
    }
    
    /**
     * Get logger by name
     */
    public static Logger getLogger(String name) {
        return new Logger(name);
    }
    
    // ========== INFO ==========
    
    public void info(String message) {
        engine.log("INFO", name, message);
    }
    
    public void info(String message, Object... args) {
        engine.log("INFO", name, message, sanitizeArgs(args));
    }
    
    // ========== DEBUG ==========
    
    public void debug(String message) {
        engine.log("DEBUG", name, message);
    }
    
    public void debug(String message, Object... args) {
        engine.log("DEBUG", name, message, sanitizeArgs(args));
    }
    
    // ========== WARN ==========
    
    public void warn(String message) {
        engine.log("WARN", name, message);
    }
    
    public void warn(String message, Object... args) {
        engine.log("WARN", name, message, sanitizeArgs(args));
    }
    
    public void warn(String message, Throwable t) {
        engine.log("WARN", name, message + ": " + t.getMessage());
    }
    
    // ========== ERROR ==========
    
    public void error(String message) {
        engine.log("ERROR", name, message);
    }
    
    public void error(String message, Object... args) {
        engine.log("ERROR", name, message, sanitizeArgs(args));
    }
    
    public void error(String message, Throwable t) {
        engine.log("ERROR", name, message + ": " + t.getMessage());
        if (t != null) {
            t.printStackTrace();
        }
    }
    
    // ========== TRACE ==========
    
    public void trace(String message) {
        engine.log("TRACE", name, message);
    }
    
    public void trace(String message, Object... args) {
        engine.log("TRACE", name, message, sanitizeArgs(args));
    }
    
    // ========== SECURITY ==========
    
    /**
     * Log with encrypted value masking
     */
    public void infoSecure(String message, Object value) {
        engine.log("INFO", name, message, maskSensitive(value));
    }
    
    /**
     * Log encrypted value (shows as [ENCRYPTED])
     */
    public void infoEncrypted(String message, Object encryptedValue) {
        engine.log("INFO", name, message, "[ENCRYPTED]");
    }
    
    /**
     * Log clear-text value (shows actual value)
     */
    public void infoClearText(String message, Object clearValue) {
        engine.log("INFO", name, message, clearValue);
    }
    
    // ========== HELPERS ==========
    
    /**
     * Sanitize arguments to prevent sensitive data leakage
     */
    private Object[] sanitizeArgs(Object[] args) {
        if (args == null) return null;
        
        Object[] sanitized = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            sanitized[i] = sanitizeValue(args[i]);
        }
        return sanitized;
    }
    
    /**
     * Sanitize a single value
     */
    private Object sanitizeValue(Object value) {
        if (value == null) return null;
        
        String str = value.toString().toLowerCase();
        
        // Check if it's a sensitive field
        if (str.contains("password") || str.contains("secret") || 
            str.contains("token") || str.contains("key")) {
            return maskSensitive(value);
        }
        
        return value;
    }
    
    /**
     * Mask sensitive values
     */
    private String maskSensitive(Object value) {
        if (value == null) return "null";
        
        String str = value.toString();
        if (str.length() <= 4) {
            return "****";
        }
        
        // Show first 2 and last 2 characters
        return str.substring(0, 2) + "****" + str.substring(str.length() - 2);
    }
    
    // ========== LEVEL CHECKS ==========
    
    public boolean isDebugEnabled() {
        return true; // Simplified - engine handles level filtering
    }
    
    public boolean isTraceEnabled() {
        return true;
    }
    
    public boolean isInfoEnabled() {
        return true;
    }
}
