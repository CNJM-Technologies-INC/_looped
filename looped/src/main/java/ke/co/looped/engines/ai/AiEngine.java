package ke.co.looped.engines.ai;

import ke.co.looped.config.AppConfig;
import ke.co.looped.core.Engine;
import ke.co.looped.core.EngineResult;
import ke.co.looped.util.Logger;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * AI Engine
 * Handles AI-powered features like content moderation, recommendations, etc.
 * Currently supports OpenAI API (can be extended for other providers)
 */
public class AiEngine implements Engine {
    private static final Logger logger = Logger.getLogger(AiEngine.class);
    private boolean initialized = false;
    private boolean enabled = false;
    private String provider;
    private String apiKey;
    private String model;
    
    @Override
    public String getName() {
        return "AiEngine";
    }
    
    @Override
    public boolean isAvailable() {
        return initialized && enabled;
    }
    
    @Override
    public EngineResult initialize() {
        try {
            logger.info("Initializing AiEngine");
            
            enabled = AppConfig.getBoolean("ai.enabled", false);
            
            if (!enabled) {
                logger.info("AI engine is disabled");
                initialized = true;
                return EngineResult.success(null, "AiEngine disabled");
            }
            
            // Load AI config
            provider = AppConfig.get("ai.provider", "openai");
            apiKey = AppConfig.get("ai.apiKey");
            model = AppConfig.get("ai.model", "gpt-3.5-turbo");
            
            if (apiKey == null) {
                logger.warn("AI API key not configured");
                initialized = true;
                return EngineResult.success(null, "AiEngine initialized (no API key)");
            }
            
            logger.info("AI provider: {}", provider);
            logger.info("AI model: {}", model);
            
            initialized = true;
            return EngineResult.success(null, "AiEngine initialized");
            
        } catch (Exception e) {
            logger.error("Failed to initialize AiEngine", e);
            return EngineResult.failure("AiEngine initialization failed", e);
        }
    }
    
    @Override
    public void shutdown() {
        logger.info("Shutting down AiEngine");
        initialized = false;
    }
    
    /**
     * Moderate content (check for inappropriate content)
     * Returns true if content is appropriate, false if flagged
     */
    public boolean moderateContent(String content) {
        if (!isAvailable()) {
            logger.warn("AiEngine not available, skipping content moderation");
            return true; // Allow by default if AI is not available
        }
        
        try {
            String prompt = "Analyze the following content for inappropriate language, scams, or prohibited items. " +
                          "Respond with only 'SAFE' or 'UNSAFE':\n\n" + content;
            
            String response = generateCompletion(prompt, 10);
            
            if (response != null && response.toUpperCase().contains("SAFE")) {
                logger.info("Content moderation: SAFE");
                return true;
            } else {
                logger.warn("Content moderation: UNSAFE");
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Content moderation failed", e);
            return true; // Allow by default on error
        }
    }
    
    /**
     * Generate item description suggestions
     */
    public String suggestDescription(String itemName, String category) {
        if (!isAvailable()) {
            logger.warn("AiEngine not available, cannot generate description");
            return null;
        }
        
        try {
            String prompt = String.format(
                "Generate a compelling product description for a second-hand %s in the %s category. " +
                "Keep it under 100 words and focus on key features buyers look for.",
                itemName, category
            );
            
            return generateCompletion(prompt, 150);
            
        } catch (Exception e) {
            logger.error("Failed to generate description", e);
            return null;
        }
    }
    
    /**
     * Categorize item automatically
     */
    public String suggestCategory(String itemName, String description) {
        if (!isAvailable()) {
            logger.warn("AiEngine not available, cannot suggest category");
            return null;
        }
        
        try {
            String prompt = String.format(
                "Based on this item name '%s' and description '%s', " +
                "suggest the most appropriate category from: Electronics, Fashion, Home & Garden, Sports, Books, Toys, Other. " +
                "Respond with only the category name.",
                itemName, description
            );
            
            return generateCompletion(prompt, 20);
            
        } catch (Exception e) {
            logger.error("Failed to suggest category", e);
            return null;
        }
    }
    
    /**
     * Generate price suggestion based on item details
     */
    public String suggestPrice(String itemName, String condition, String description) {
        if (!isAvailable()) {
            logger.warn("AiEngine not available, cannot suggest price");
            return null;
        }
        
        try {
            String prompt = String.format(
                "Suggest a fair market price in KES for this second-hand item:\n" +
                "Name: %s\nCondition: %s\nDescription: %s\n" +
                "Respond with only the price range (e.g., '5000-7000').",
                itemName, condition, description
            );
            
            return generateCompletion(prompt, 30);
            
        } catch (Exception e) {
            logger.error("Failed to suggest price", e);
            return null;
        }
    }
    
    /**
     * Generate completion using OpenAI API
     */
    private String generateCompletion(String prompt, int maxTokens) {
        if (!"openai".equals(provider)) {
            logger.warn("Only OpenAI provider is currently supported");
            return null;
        }
        
        try {
            String endpoint = "https://api.openai.com/v1/chat/completions";
            
            // Prepare request body
            String requestBody = String.format(
                "{\"model\":\"%s\",\"messages\":[{\"role\":\"user\",\"content\":\"%s\"}],\"max_tokens\":%d,\"temperature\":0.7}",
                model,
                prompt.replace("\"", "\\\"").replace("\n", "\\n"),
                maxTokens
            );
            
            // Create connection
            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setDoOutput(true);
            
            // Send request
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            // Get response
            int responseCode = conn.getResponseCode();
            
            if (responseCode == 200) {
                BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)
                );
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
                br.close();
                
                // Parse response (simple extraction)
                String responseStr = response.toString();
                int contentStart = responseStr.indexOf("\"content\":\"") + 11;
                int contentEnd = responseStr.indexOf("\"", contentStart);
                
                if (contentStart > 10 && contentEnd > contentStart) {
                    String content = responseStr.substring(contentStart, contentEnd);
                    // Unescape
                    content = content.replace("\\n", "\n").replace("\\\"", "\"");
                    return content.trim();
                }
            } else {
                logger.error("OpenAI API error. Response code: {}", responseCode);
            }
            
            return null;
            
        } catch (Exception e) {
            logger.error("Failed to generate completion", e);
            return null;
        }
    }
}
