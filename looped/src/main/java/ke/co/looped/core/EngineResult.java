package ke.co.looped.core;

/**
 * Standard result wrapper for all engine operations.
 * Ensures engines never throw exceptions - they return success/failure.
 */
public class EngineResult {
    private final boolean success;
    private final Object data;
    private final String error;
    private final String message;
    
    private EngineResult(boolean success, Object data, String message, String error) {
        this.success = success;
        this.data = data;
        this.message = message;
        this.error = error;
    }
    
    public static EngineResult success(Object data) {
        return new EngineResult(true, data, null, null);
    }
    
    public static EngineResult success(Object data, String message) {
        return new EngineResult(true, data, message, null);
    }
    
    public static EngineResult failure(String error) {
        return new EngineResult(false, null, null, error);
    }
    
    public static EngineResult failure(String error, Exception e) {
        String fullError = error + ": " + e.getMessage();
        return new EngineResult(false, null, null, fullError);
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public Object getData() {
        return data;
    }
    
    public <T> T getData(Class<T> type) {
        if (data == null) return null;
        return type.cast(data);
    }
    
    public String getError() {
        return error;
    }
    
    public String getMessage() {
        return message;
    }
    
    @Override
    public String toString() {
        if (success) {
            return "EngineResult{success=true, message='" + message + "'}";
        } else {
            return "EngineResult{success=false, error='" + error + "'}";
        }
    }
}
