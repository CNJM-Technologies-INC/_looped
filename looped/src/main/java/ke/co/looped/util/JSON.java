package ke.co.looped.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import java.lang.reflect.Type;

/**
 * JSON serialization/deserialization utility
 */
public class JSON {
    private static final Gson gson = new GsonBuilder()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .setPrettyPrinting()
            .create();
    
    private static final Gson gsonCompact = new GsonBuilder()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .create();
    
    /**
     * Convert object to JSON string (pretty printed)
     */
    public static String toJson(Object obj) {
        if (obj == null) return "null";
        return gson.toJson(obj);
    }
    
    /**
     * Convert object to JSON string (compact)
     */
    public static String toJsonCompact(Object obj) {
        if (obj == null) return "null";
        return gsonCompact.toJson(obj);
    }
    
    /**
     * Parse JSON string to object
     */
    public static <T> T fromJson(String json, Class<T> classOfT) {
        if (json == null || json.trim().isEmpty()) return null;
        try {
            return gson.fromJson(json, classOfT);
        } catch (JsonSyntaxException e) {
            throw new RuntimeException("Failed to parse JSON: " + e.getMessage(), e);
        }
    }
    
    /**
     * Parse JSON string to object with generic type
     */
    public static <T> T fromJson(String json, Type typeOfT) {
        if (json == null || json.trim().isEmpty()) return null;
        try {
            return gson.fromJson(json, typeOfT);
        } catch (JsonSyntaxException e) {
            throw new RuntimeException("Failed to parse JSON: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get string value from JsonObject
     */
    public static String getString(com.google.gson.JsonObject json, String key) {
        if (json == null || !json.has(key) || json.get(key).isJsonNull()) {
            return null;
        }
        return json.get(key).getAsString();
    }
    
    /**
     * Get int value from JsonObject
     */
    public static Integer getInt(com.google.gson.JsonObject json, String key) {
        if (json == null || !json.has(key) || json.get(key).isJsonNull()) {
            return null;
        }
        return json.get(key).getAsInt();
    }
    
    /**
     * Get boolean value from JsonObject
     */
    public static Boolean getBoolean(com.google.gson.JsonObject json, String key) {
        if (json == null || !json.has(key) || json.get(key).isJsonNull()) {
            return null;
        }
        return json.get(key).getAsBoolean();
    }
}
