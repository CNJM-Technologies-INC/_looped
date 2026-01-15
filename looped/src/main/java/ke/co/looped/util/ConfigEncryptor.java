package ke.co.looped.util;

import ke.co.looped.core.EngineResult;
import ke.co.looped.engines.config.ConfigEncryptionEngine;

/**
 * CLI utility to encrypt/decrypt configuration values
 * 
 * Usage:
 *   java -cp looped.jar ke.co.looped.util.ConfigEncryptor encrypt <config-file-path>
 *   java -cp looped.jar ke.co.looped.util.ConfigEncryptor decrypt <config-file-path>
 *   java -cp looped.jar ke.co.looped.util.ConfigEncryptor encrypt-value <clear-text-value>
 */
public class ConfigEncryptor {
    
    public static void main(String[] args) {
        if (args.length < 1) {
            printUsage();
            System.exit(1);
        }
        
        String command = args[0].toLowerCase();
        ConfigEncryptionEngine engine = new ConfigEncryptionEngine();
        engine.initialize();
        
        switch (command) {
            case "encrypt":
                if (args.length < 2) {
                    System.err.println("Error: Config file path required");
                    printUsage();
                    System.exit(1);
                }
                encryptConfigFile(engine, args[1]);
                break;
                
            case "decrypt":
                if (args.length < 2) {
                    System.err.println("Error: Config file path required");
                    printUsage();
                    System.exit(1);
                }
                decryptConfigFile(engine, args[1]);
                break;
                
            case "encrypt-value":
                if (args.length < 2) {
                    System.err.println("Error: Value to encrypt required");
                    printUsage();
                    System.exit(1);
                }
                encryptValue(engine, args[1]);
                break;
                
            case "decrypt-value":
                if (args.length < 2) {
                    System.err.println("Error: Value to decrypt required");
                    printUsage();
                    System.exit(1);
                }
                decryptValue(engine, args[1]);
                break;
                
            default:
                System.err.println("Error: Unknown command: " + command);
                printUsage();
                System.exit(1);
        }
    }
    
    private static void encryptConfigFile(ConfigEncryptionEngine engine, String configPath) {
        System.out.println("Encrypting config file: " + configPath);
        EngineResult result = engine.encryptConfigFile(configPath);
        
        if (result.isSuccess()) {
            System.out.println("✓ Success: " + result.getMessage());
            System.out.println("  Encrypted " + result.getData() + " values");
        } else {
            System.err.println("✗ Failed: " + result.getError());
            System.exit(1);
        }
    }
    
    private static void decryptConfigFile(ConfigEncryptionEngine engine, String configPath) {
        System.out.println("Decrypting config file: " + configPath);
        EngineResult result = engine.decryptConfigFile(configPath);
        
        if (result.isSuccess()) {
            System.out.println("✓ Success: " + result.getMessage());
            System.out.println("  Decrypted " + result.getData() + " values");
        } else {
            System.err.println("✗ Failed: " + result.getError());
            System.exit(1);
        }
    }
    
    private static void encryptValue(ConfigEncryptionEngine engine, String clearText) {
        try {
            String encrypted = engine.encrypt(clearText);
            System.out.println("Clear-text: " + clearText);
            System.out.println("Encrypted:  " + encrypted);
            System.out.println();
            System.out.println("Use this in your XML:");
            System.out.println("<password type=\"encrypted\">" + encrypted + "</password>");
        } catch (Exception e) {
            System.err.println("✗ Failed to encrypt: " + e.getMessage());
            System.exit(1);
        }
    }
    
    private static void decryptValue(ConfigEncryptionEngine engine, String encrypted) {
        try {
            String decrypted = engine.decrypt(encrypted);
            System.out.println("Encrypted:  " + encrypted);
            System.out.println("Decrypted:  " + decrypted);
        } catch (Exception e) {
            System.err.println("✗ Failed to decrypt: " + e.getMessage());
            System.exit(1);
        }
    }
    
    private static void printUsage() {
        System.out.println();
        System.out.println("Config Encryptor - Encrypt/Decrypt configuration values");
        System.out.println();
        System.out.println("Usage:");
        System.out.println("  Encrypt all clear-text values in config file:");
        System.out.println("    java -cp looped.jar ke.co.looped.util.ConfigEncryptor encrypt <config-file-path>");
        System.out.println();
        System.out.println("  Decrypt all encrypted values in config file:");
        System.out.println("    java -cp looped.jar ke.co.looped.util.ConfigEncryptor decrypt <config-file-path>");
        System.out.println();
        System.out.println("  Encrypt a single value:");
        System.out.println("    java -cp looped.jar ke.co.looped.util.ConfigEncryptor encrypt-value <clear-text>");
        System.out.println();
        System.out.println("  Decrypt a single value:");
        System.out.println("    java -cp looped.jar ke.co.looped.util.ConfigEncryptor decrypt-value <encrypted-text>");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java -cp looped.jar ke.co.looped.util.ConfigEncryptor encrypt src/main/resources/config/application.xml");
        System.out.println("  java -cp looped.jar ke.co.looped.util.ConfigEncryptor encrypt-value mySecretPassword123");
        System.out.println();
    }
}
