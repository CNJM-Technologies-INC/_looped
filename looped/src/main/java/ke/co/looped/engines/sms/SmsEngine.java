package ke.co.looped.engines.sms;

import ke.co.looped.config.AppConfig;
import ke.co.looped.core.Engine;
import ke.co.looped.core.EngineResult;
import ke.co.looped.util.Logger;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * SMS Engine
 * Handles SMS sending via Africa's Talking API
 */
public class SmsEngine implements Engine {
    private static final Logger logger = Logger.getLogger(SmsEngine.class);
    private boolean initialized = false;
    private boolean enabled = false;
    private String provider;
    private String apiKey;
    private String username;
    private String senderId;
    private ExecutorService executor;
    
    @Override
    public String getName() {
        return "SmsEngine";
    }
    
    @Override
    public boolean isAvailable() {
        return initialized && enabled;
    }
    
    @Override
    public EngineResult initialize() {
        try {
            logger.info("Initializing SmsEngine");
            
            enabled = AppConfig.getBoolean("sms.enabled", false);
            
            if (!enabled) {
                logger.info("SMS engine is disabled");
                initialized = true;
                return EngineResult.success(null, "SmsEngine disabled");
            }
            
            // Load SMS config
            provider = AppConfig.get("sms.provider", "africas_talking");
            apiKey = AppConfig.get("sms.apiKey");
            username = AppConfig.get("sms.username");
            senderId = AppConfig.get("sms.senderId", "LOOPED");
            
            if (apiKey == null || username == null) {
                logger.warn("SMS API credentials not configured");
                initialized = true;
                return EngineResult.success(null, "SmsEngine initialized (no credentials)");
            }
            
            // Create thread pool for async sending
            executor = Executors.newFixedThreadPool(2);
            
            logger.info("SMS provider: {}", provider);
            logger.info("SMS username: {}", username);
            logger.info("SMS sender ID: {}", senderId);
            
            initialized = true;
            return EngineResult.success(null, "SmsEngine initialized");
            
        } catch (Exception e) {
            logger.error("Failed to initialize SmsEngine", e);
            return EngineResult.failure("SmsEngine initialization failed", e);
        }
    }
    
    @Override
    public void shutdown() {
        logger.info("Shutting down SmsEngine");
        if (executor != null) {
            executor.shutdown();
        }
        initialized = false;
    }
    
    /**
     * Send SMS synchronously
     */
    public boolean sendSms(String to, String message) {
        if (!isAvailable()) {
            logger.warn("SmsEngine not available, skipping SMS to: {}", to);
            return false;
        }
        
        try {
            if ("africas_talking".equals(provider)) {
                return sendViaAfricasTalking(to, message);
            } else {
                logger.warn("Unknown SMS provider: {}", provider);
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Failed to send SMS to: {}", to, e);
            return false;
        }
    }
    
    /**
     * Send SMS asynchronously
     */
    public void sendSmsAsync(String to, String message) {
        if (!isAvailable()) {
            logger.warn("SmsEngine not available, skipping SMS to: {}", to);
            return;
        }
        
        executor.submit(() -> sendSms(to, message));
    }
    
    /**
     * Send verification code
     */
    public boolean sendVerificationCode(String phoneNumber, String code) {
        String message = String.format("Your Looped verification code is: %s. Valid for 15 minutes.", code);
        return sendSms(phoneNumber, message);
    }
    
    /**
     * Send verification code asynchronously
     */
    public void sendVerificationCodeAsync(String phoneNumber, String code) {
        if (!isAvailable()) {
            logger.warn("SmsEngine not available, skipping verification SMS");
            return;
        }
        
        executor.submit(() -> sendVerificationCode(phoneNumber, code));
    }
    
    /**
     * Send SMS via Africa's Talking API
     */
    private boolean sendViaAfricasTalking(String to, String message) {
        try {
            // Africa's Talking API endpoint
            String endpoint = "https://api.africastalking.com/version1/messaging";
            
            // Prepare request body
            String body = "username=" + URLEncoder.encode(username, StandardCharsets.UTF_8.toString()) +
                         "&to=" + URLEncoder.encode(to, StandardCharsets.UTF_8.toString()) +
                         "&message=" + URLEncoder.encode(message, StandardCharsets.UTF_8.toString());
            
            if (senderId != null && !senderId.isEmpty()) {
                body += "&from=" + URLEncoder.encode(senderId, StandardCharsets.UTF_8.toString());
            }
            
            // Create connection
            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setRequestProperty("apiKey", apiKey);
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);
            
            // Send request
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = body.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            // Get response
            int responseCode = conn.getResponseCode();
            
            if (responseCode == 200 || responseCode == 201) {
                logger.info("SMS sent to: {}", to);
                return true;
            } else {
                logger.error("Failed to send SMS. Response code: {}", responseCode);
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Failed to send SMS via Africa's Talking", e);
            return false;
        }
    }
}
