package ke.co.looped.api.handlers;

import io.undertow.server.HttpHandler;
import io.undertow.server.HttpServerExchange;
import ke.co.looped.config.DatabaseConfig;
import ke.co.looped.core.EngineRegistry;
import ke.co.looped.util.HTTP;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Health check endpoint handler
 */
public class HealthHandler implements HttpHandler {
    
    @Override
    public void handleRequest(HttpServerExchange exchange) {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "ok");
        health.put("time", ZonedDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        health.put("database", DatabaseConfig.isAvailable() ? "connected" : "disconnected");
        
        // Check engine status
        Map<String, Boolean> engines = new HashMap<>();
        EngineRegistry.getAll().forEach((name, engine) -> {
            engines.put(name, engine.isAvailable());
        });
        health.put("engines", engines);
        
        HTTP.sendSuccess(exchange, health);
    }
}
