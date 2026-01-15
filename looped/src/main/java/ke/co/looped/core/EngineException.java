package ke.co.looped.core;

/**
 * Exception for engine-level errors.
 * Should be caught and converted to EngineResult.failure()
 */
public class EngineException extends Exception {
    
    public EngineException(String message) {
        super(message);
    }
    
    public EngineException(String message, Throwable cause) {
        super(message, cause);
    }
}
