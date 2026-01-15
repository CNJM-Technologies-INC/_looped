package ke.co.looped.config;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * XML-based application configuration loader with encryption support
 */
public class AppConfig {
    private static final Map<String, ConfigValue> config = new HashMap<>();
    private static boolean loaded = false;
    
    // Encryption key for encrypted values (should be externalized in production)
    private static final String ENCRYPTION_KEY = "LoopedSecretKey16"; // 16 bytes for AES-128
    
    /**
     * Configuration value with type information
     */
    private static class ConfigValue {
        final String value;
        final String type;
        
        ConfigValue(String value, String type) {
            this.value = value;
            this.type = type;
        }
        
        boolean isEncrypted() {
            return "encrypted".equalsIgnoreCase(type);
        }
        
        boolean isClearText() {
            return "clear-text".equalsIgnoreCase(type);
        }
    }
    
    /**
     * Load configuration from application.xml
     */
    public static void load() {
        if (loaded) return;
        
        try (InputStream input = AppConfig.class.getClassLoader()
                .getResourceAsStream("config/application.xml")) {
            
            if (input == null) {
                throw new RuntimeException("application.xml not found in config/");
            }
            
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(input);
            doc.getDocumentElement().normalize();
            
            // Parse XML into flat key-value map
            parseElement(doc.getDocumentElement(), "");
            
            loaded = true;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to load application.xml: " + e.getMessage(), e);
        }
    }
    
    /**
     * Recursively parse XML elements into flat key-value structure
     */
    private static void parseElement(Element element, String prefix) {
        NodeList children = element.getChildNodes();
        
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element child = (Element) node;
                String key = prefix.isEmpty() ? child.getNodeName() : prefix + "." + child.getNodeName();
                
                // Check if element has text content (leaf node)
                String textContent = child.getTextContent().trim();
                NodeList grandChildren = child.getChildNodes();
                boolean hasElementChildren = false;
                
                for (int j = 0; j < grandChildren.getLength(); j++) {
                    if (grandChildren.item(j).getNodeType() == Node.ELEMENT_NODE) {
                        hasElementChildren = true;
                        break;
                    }
                }
                
                if (!hasElementChildren && !textContent.isEmpty()) {
                    // Leaf node - store value
                    String type = child.getAttribute("type");
                    if (type == null || type.isEmpty()) {
                        type = "clear-text";
                    }
                    config.put(key, new ConfigValue(textContent, type));
                } else {
                    // Parent node - recurse
                    parseElement(child, key);
                }
            }
        }
    }
    
    /**
     * Get configuration value (decrypts if encrypted)
     */
    public static String get(String key) {
        if (!loaded) load();
        
        ConfigValue configValue = config.get(key);
        if (configValue == null) return null;
        
        if (configValue.isEncrypted()) {
            return decrypt(configValue.value);
        }
        
        return configValue.value;
    }
    
    /**
     * Get configuration value with default
     */
    public static String get(String key, String defaultValue) {
        String value = get(key);
        return value != null ? value : defaultValue;
    }
    
    /**
     * Get integer configuration value
     */
    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Get long configuration value
     */
    public static long getLong(String key, long defaultValue) {
        String value = get(key);
        if (value == null) return defaultValue;
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Get boolean configuration value
     */
    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        if (value == null) return defaultValue;
        return Boolean.parseBoolean(value);
    }
    
    /**
     * Check if a key is encrypted
     */
    public static boolean isEncrypted(String key) {
        if (!loaded) load();
        ConfigValue configValue = config.get(key);
        return configValue != null && configValue.isEncrypted();
    }
    
    /**
     * Get raw value without decryption (for logging)
     */
    public static String getRaw(String key) {
        if (!loaded) load();
        ConfigValue configValue = config.get(key);
        return configValue != null ? configValue.value : null;
    }
    
    /**
     * Decrypt an encrypted value
     */
    private static String decrypt(String encryptedValue) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(ENCRYPTION_KEY.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            
            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedValue));
            return new String(decryptedBytes);
        } catch (Exception e) {
            // If decryption fails, return as-is (might be clear-text marked as encrypted)
            return encryptedValue;
        }
    }
    
    /**
     * Encrypt a value (utility for generating encrypted config values)
     */
    public static String encrypt(String clearText) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(ENCRYPTION_KEY.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            
            byte[] encryptedBytes = cipher.doFinal(clearText.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt value: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get all configuration keys (for debugging)
     */
    public static Map<String, String> getAllKeys() {
        if (!loaded) load();
        Map<String, String> result = new HashMap<>();
        config.forEach((key, value) -> {
            if (value.isEncrypted()) {
                result.put(key, "[ENCRYPTED]");
            } else {
                result.put(key, value.value);
            }
        });
        return result;
    }
}
