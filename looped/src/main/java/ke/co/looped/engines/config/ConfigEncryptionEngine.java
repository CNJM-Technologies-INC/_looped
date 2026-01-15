package ke.co.looped.engines.config;

import ke.co.looped.core.Engine;
import ke.co.looped.core.EngineResult;
import ke.co.looped.util.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.InputStream;
import java.util.Base64;

/**
 * Config Encryption Engine
 * Encrypts clear-text values in application.xml and updates type to "encrypted"
 */
public class ConfigEncryptionEngine implements Engine {
    private static final Logger logger = Logger.getLogger(ConfigEncryptionEngine.class);
    private static final String ENCRYPTION_KEY = "LoopedSecretKey16"; // 16 bytes for AES-128
    private boolean initialized = false;
    
    @Override
    public String getName() {
        return "ConfigEncryptionEngine";
    }
    
    @Override
    public boolean isAvailable() {
        return initialized;
    }
    
    @Override
    public EngineResult initialize() {
        try {
            logger.info("Initializing ConfigEncryptionEngine");
            initialized = true;
            return EngineResult.success(null, "ConfigEncryptionEngine initialized");
        } catch (Exception e) {
            logger.error("Failed to initialize ConfigEncryptionEngine", e);
            return EngineResult.failure("ConfigEncryptionEngine initialization failed", e);
        }
    }
    
    @Override
    public void shutdown() {
        logger.info("Shutting down ConfigEncryptionEngine");
        initialized = false;
    }
    
    /**
     * Encrypt a clear-text value
     */
    public String encrypt(String clearText) {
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
     * Decrypt an encrypted value
     */
    public String decrypt(String encryptedValue) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(ENCRYPTION_KEY.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedValue));
            return new String(decryptedBytes);
        } catch (Exception e) {
            return encryptedValue; // Return as-is if decryption fails
        }
    }
    
    /**
     * Encrypt all clear-text values in application.xml and update the file
     */
    public EngineResult encryptConfigFile(String configPath) {
        try {
            File configFile = new File(configPath);
            if (!configFile.exists()) {
                return EngineResult.failure("Config file not found: " + configPath);
            }
            
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(configFile);
            doc.getDocumentElement().normalize();
            
            int encryptedCount = encryptElements(doc.getDocumentElement());
            
            // Write back to file without adding blank lines
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
            transformer.setOutputProperty(OutputKeys.STANDALONE, "no");
            
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(configFile);
            transformer.transform(source, result);
            
            logger.info("Encrypted {} values in config file", encryptedCount);
            return EngineResult.success(encryptedCount, "Encrypted " + encryptedCount + " values");
            
        } catch (Exception e) {
            logger.error("Failed to encrypt config file", e);
            return EngineResult.failure("Failed to encrypt config file", e);
        }
    }
    
    /**
     * Recursively encrypt clear-text elements
     */
    private int encryptElements(Element element) {
        int count = 0;
        NodeList children = element.getChildNodes();
        
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element child = (Element) node;
                String type = child.getAttribute("type");
                
                // Check if it's a leaf node with clear-text
                String textContent = child.getTextContent().trim();
                NodeList grandChildren = child.getChildNodes();
                boolean hasElementChildren = false;
                
                for (int j = 0; j < grandChildren.getLength(); j++) {
                    if (grandChildren.item(j).getNodeType() == Node.ELEMENT_NODE) {
                        hasElementChildren = true;
                        break;
                    }
                }
                
                if (!hasElementChildren && !textContent.isEmpty() && "clear-text".equalsIgnoreCase(type)) {
                    // Encrypt this value
                    String encrypted = encrypt(textContent);
                    child.setTextContent(encrypted);
                    child.setAttribute("type", "encrypted");
                    count++;
                    logger.debug("Encrypted: {}", child.getNodeName());
                } else if (hasElementChildren) {
                    // Recurse into children
                    count += encryptElements(child);
                }
            }
        }
        
        return count;
    }
    
    /**
     * Change encrypted values back to clear-text (decrypt and update type)
     */
    public EngineResult decryptConfigFile(String configPath) {
        try {
            File configFile = new File(configPath);
            if (!configFile.exists()) {
                return EngineResult.failure("Config file not found: " + configPath);
            }
            
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(configFile);
            doc.getDocumentElement().normalize();
            
            int decryptedCount = decryptElements(doc.getDocumentElement());
            
            // Write back to file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
            transformer.setOutputProperty(OutputKeys.STANDALONE, "no");
            
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(configFile);
            transformer.transform(source, result);
            
            logger.info("Decrypted {} values in config file", decryptedCount);
            return EngineResult.success(decryptedCount, "Decrypted " + decryptedCount + " values");
            
        } catch (Exception e) {
            logger.error("Failed to decrypt config file", e);
            return EngineResult.failure("Failed to decrypt config file", e);
        }
    }
    
    /**
     * Recursively decrypt encrypted elements
     */
    private int decryptElements(Element element) {
        int count = 0;
        NodeList children = element.getChildNodes();
        
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element child = (Element) node;
                String type = child.getAttribute("type");
                
                String textContent = child.getTextContent().trim();
                NodeList grandChildren = child.getChildNodes();
                boolean hasElementChildren = false;
                
                for (int j = 0; j < grandChildren.getLength(); j++) {
                    if (grandChildren.item(j).getNodeType() == Node.ELEMENT_NODE) {
                        hasElementChildren = true;
                        break;
                    }
                }
                
                if (!hasElementChildren && !textContent.isEmpty() && "encrypted".equalsIgnoreCase(type)) {
                    // Decrypt this value
                    String decrypted = decrypt(textContent);
                    child.setTextContent(decrypted);
                    child.setAttribute("type", "clear-text");
                    count++;
                    logger.debug("Decrypted: {}", child.getNodeName());
                } else if (hasElementChildren) {
                    // Recurse into children
                    count += decryptElements(child);
                }
            }
        }
        
        return count;
    }
}
