package ke.co.looped.engines.logging;

import ke.co.looped.config.AppConfig;
import ke.co.looped.core.Engine;
import ke.co.looped.core.EngineResult;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Logging Engine - Reads config from application.xml
 * Provides simple, clean logging without external dependencies
 */
public class LoggingEngine implements Engine {
    private static LoggingEngine instance;
    private boolean initialized = false;
    private String logLevel = "INFO";
    private boolean consoleEnabled = true;
    private boolean fileEnabled = true;
    private String logDirectory = "logs";
    private String logFilename = "looped.log";
    private long maxFileSize = 10485760; // 10MB
    private int maxFiles = 10;
    private String consolePattern = "%time% %-5level [%thread%] %logger% - %message%";
    private String filePattern = "%datetime% %-5level [%thread%] %logger% - %message%";
    private boolean colorsEnabled = true;
    private Map<String, String> packageLevels = new HashMap<>();
    private ConcurrentLinkedQueue<String> logQueue = new ConcurrentLinkedQueue<>();
    private File currentLogFile;
    private PrintWriter fileWriter;
    
    // ANSI color codes
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String GRAY = "\u001B[90m";
    
    private LoggingEngine() {}
    
    public static LoggingEngine getInstance() {
        if (instance == null) {
            instance = new LoggingEngine();
        }
        return instance;
    }
    
    @Override
    public String getName() {
        return "LoggingEngine";
    }
    
    @Override
    public boolean isAvailable() {
        return initialized;
    }
    
    @Override
    public EngineResult initialize() {
        try {
            // Load config from application.xml
            logLevel = AppConfig.get("logging.level", "INFO");
            consoleEnabled = AppConfig.getBoolean("logging.console.enabled", true);
            consolePattern = AppConfig.get("logging.console.pattern", consolePattern);
            colorsEnabled = AppConfig.getBoolean("logging.console.colors", true);
            fileEnabled = AppConfig.getBoolean("logging.file.enabled", true);
            logDirectory = AppConfig.get("logging.file.directory", "logs");
            logFilename = AppConfig.get("logging.file.filename", "looped.log");
            maxFileSize = AppConfig.getLong("logging.file.maxSize", 10485760);
            maxFiles = AppConfig.getInt("logging.file.maxFiles", 10);
            filePattern = AppConfig.get("logging.file.pattern", filePattern);
            
            // Setup file logging
            if (fileEnabled) {
                setupFileLogging();
            }
            
            initialized = true;
            return EngineResult.success(null, "LoggingEngine initialized");
        } catch (Exception e) {
            return EngineResult.failure("LoggingEngine initialization failed", e);
        }
    }
    
    @Override
    public void shutdown() {
        if (fileWriter != null) {
            fileWriter.close();
        }
        initialized = false;
    }
    
    private void setupFileLogging() throws IOException {
        File logDir = new File(logDirectory);
        if (!logDir.exists()) {
            logDir.mkdirs();
        }
        currentLogFile = new File(logDir, logFilename);
        fileWriter = new PrintWriter(new FileWriter(currentLogFile, true), true);
    }
    
    public void log(String level, String logger, String message, Object... args) {
        if (!shouldLog(level, logger)) {
            return;
        }
        
        String formattedMessage = formatMessage(message, args);
        
        if (consoleEnabled) {
            logToConsole(level, logger, formattedMessage);
        }
        
        if (fileEnabled && fileWriter != null) {
            logToFile(level, logger, formattedMessage);
        }
    }
    
    private boolean shouldLog(String level, String logger) {
        int levelValue = getLevelValue(level);
        int configuredLevel = getLevelValue(logLevel);
        
        // Check package-specific levels
        for (Map.Entry<String, String> entry : packageLevels.entrySet()) {
            if (logger.startsWith(entry.getKey())) {
                configuredLevel = getLevelValue(entry.getValue());
                break;
            }
        }
        
        return levelValue >= configuredLevel;
    }
    
    private int getLevelValue(String level) {
        switch (level.toUpperCase()) {
            case "TRACE": return 0;
            case "DEBUG": return 1;
            case "INFO": return 2;
            case "WARN": return 3;
            case "ERROR": return 4;
            default: return 2;
        }
    }
    
    private String formatMessage(String message, Object... args) {
        if (args == null || args.length == 0) {
            return message;
        }
        
        String result = message;
        for (Object arg : args) {
            result = result.replaceFirst("\\{\\}", String.valueOf(arg));
        }
        return result;
    }
    
    private void logToConsole(String level, String logger, String message) {
        String pattern = consolePattern;
        String output = pattern
            .replace("%time%", new SimpleDateFormat("HH:mm:ss.SSS").format(new Date()))
            .replace("%datetime%", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date()))
            .replace("%level%", level)
            .replace("%-5level", String.format("%-5s", level))
            .replace("%thread%", Thread.currentThread().getName())
            .replace("%logger%", shortenLogger(logger))
            .replace("%message%", message);
        
        if (colorsEnabled) {
            output = colorize(level, output);
        }
        
        System.out.println(output);
    }
    
    private void logToFile(String level, String logger, String message) {
        if (fileWriter == null) return;
        
        // Check file size and rotate if needed
        if (currentLogFile.length() > maxFileSize) {
            rotateLogFile();
        }
        
        String pattern = filePattern;
        String output = pattern
            .replace("%time%", new SimpleDateFormat("HH:mm:ss.SSS").format(new Date()))
            .replace("%datetime%", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date()))
            .replace("%level%", level)
            .replace("%-5level", String.format("%-5s", level))
            .replace("%thread%", Thread.currentThread().getName())
            .replace("%logger%", logger)
            .replace("%message%", message);
        
        fileWriter.println(output);
    }
    
    private void rotateLogFile() {
        try {
            fileWriter.close();
            
            // Rotate existing files
            for (int i = maxFiles - 1; i > 0; i--) {
                File oldFile = new File(logDirectory, logFilename + "." + i);
                File newFile = new File(logDirectory, logFilename + "." + (i + 1));
                if (oldFile.exists()) {
                    if (newFile.exists()) {
                        newFile.delete();
                    }
                    oldFile.renameTo(newFile);
                }
            }
            
            // Rename current log file
            File rotatedFile = new File(logDirectory, logFilename + ".1");
            if (rotatedFile.exists()) {
                rotatedFile.delete();
            }
            currentLogFile.renameTo(rotatedFile);
            
            // Create new log file
            setupFileLogging();
        } catch (IOException e) {
            System.err.println("Failed to rotate log file: " + e.getMessage());
        }
    }
    
    private String shortenLogger(String logger) {
        String[] parts = logger.split("\\.");
        if (parts.length <= 3) {
            return logger;
        }
        
        StringBuilder shortened = new StringBuilder();
        for (int i = 0; i < parts.length - 1; i++) {
            shortened.append(parts[i].charAt(0)).append(".");
        }
        shortened.append(parts[parts.length - 1]);
        return shortened.toString();
    }
    
    private String colorize(String level, String message) {
        switch (level.toUpperCase()) {
            case "ERROR":
                return RED + message + RESET;
            case "WARN":
                return YELLOW + message + RESET;
            case "DEBUG":
                return GRAY + message + RESET;
            case "INFO":
                return message;
            default:
                return message;
        }
    }
}
