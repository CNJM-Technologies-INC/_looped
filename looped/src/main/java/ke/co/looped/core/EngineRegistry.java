package ke.co.looped.core;

import ke.co.looped.util.Logger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central registry for all engines.
 * Manages engine lifecycle and provides access to engines.
 */
public class EngineRegistry {
    private static final Logger logger = Logger.getLogger(EngineRegistry.class);
    private static final Map<String, Engine> engines = new ConcurrentHashMap<>();
    
    /**
     * Register an engine
     */
    public static void register(Engine engine) {
        String name = engine.getName();
        logger.info("Registering engine: {}", name);
        
        EngineResult result = engine.initialize();
        if (result.isSuccess()) {
            engines.put(name, engine);
            logger.info("Engine {} initialized successfully", name);
        } else {
            logger.error("Engine {} failed to initialize: {}", name, result.getError());
            // Still register it, but it will report as unavailable
            engines.put(name, engine);
        }
    }
    
    /**
     * Get an engine by name
     */
    public static Engine get(String name) {
        return engines.get(name);
    }
    
    /**
     * Check if an engine is registered and available
     */
    public static boolean isAvailable(String name) {
        Engine engine = engines.get(name);
        return engine != null && engine.isAvailable();
    }
    
    /**
     * Get all registered engines
     */
    public static Map<String, Engine> getAll() {
        return Map.copyOf(engines);
    }
    
    /**
     * Shutdown all engines
     */
    public static void shutdownAll() {
        logger.info("Shutting down all engines...");
        for (Map.Entry<String, Engine> entry : engines.entrySet()) {
            try {
                logger.info("Shutting down engine: {}", entry.getKey());
                entry.getValue().shutdown();
            } catch (Exception e) {
                logger.error("Error shutting down engine {}: {}", entry.getKey(), e.getMessage());
            }
        }
        engines.clear();
        logger.info("All engines shut down");
    }
}
