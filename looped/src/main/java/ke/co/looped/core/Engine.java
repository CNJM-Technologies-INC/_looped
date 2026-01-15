package ke.co.looped.core;

/**
 * Base interface for all engines in the system.
 * Engines are fail-safe: they never throw exceptions, always return EngineResult.
 * If an engine fails, the app continues with degraded functionality.
 */
public interface Engine {
    
    /**
     * Get the engine name
     */
    String getName();
    
    /**
     * Check if engine is available and healthy
     */
    boolean isAvailable();
    
    /**
     * Initialize the engine
     */
    EngineResult initialize();
    
    /**
     * Shutdown the engine gracefully
     */
    void shutdown();
}
