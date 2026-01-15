package ke.co.looped.engines.router;

import io.undertow.Handlers;
import io.undertow.server.HttpHandler;
import io.undertow.server.RoutingHandler;
import io.undertow.util.Methods;
import ke.co.looped.core.Engine;
import ke.co.looped.core.EngineResult;
import ke.co.looped.util.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Router Engine - Manages HTTP routing
 */
public class RouterEngine implements Engine {
    private static final Logger logger = Logger.getLogger(RouterEngine.class);
    private final RoutingHandler routingHandler;
    private final List<Route> routes;
    private boolean initialized = false;
    
    public RouterEngine() {
        this.routingHandler = Handlers.routing();
        this.routes = new ArrayList<>();
    }
    
    @Override
    public String getName() {
        return "RouterEngine";
    }
    
    @Override
    public boolean isAvailable() {
        return initialized;
    }
    
    @Override
    public EngineResult initialize() {
        try {
            logger.info("Initializing RouterEngine");
            
            // Add fallback handler for 404
            routingHandler.setFallbackHandler(exchange -> {
                exchange.setStatusCode(404);
                exchange.getResponseSender().send("{\"status\":false,\"error\":\"Route not found\"}");
            });
            
            initialized = true;
            return EngineResult.success(null, "RouterEngine initialized");
        } catch (Exception e) {
            logger.error("Failed to initialize RouterEngine", e);
            return EngineResult.failure("RouterEngine initialization failed", e);
        }
    }
    
    @Override
    public void shutdown() {
        logger.info("Shutting down RouterEngine");
        routes.clear();
        initialized = false;
    }
    
    /**
     * Add a route
     */
    public void addRoute(Route route) {
        routes.add(route);
        routingHandler.add(route.getMethod(), route.getPath(), route.getHandler());
        logger.info("Route registered: {}", route);
    }
    
    /**
     * Add GET route
     */
    public void get(String path, HttpHandler handler) {
        addRoute(new Route(Methods.GET, path, handler));
    }
    
    /**
     * Add POST route
     */
    public void post(String path, HttpHandler handler) {
        addRoute(new Route(Methods.POST, path, handler));
    }
    
    /**
     * Add PUT route
     */
    public void put(String path, HttpHandler handler) {
        addRoute(new Route(Methods.PUT, path, handler));
    }
    
    /**
     * Add PATCH route
     */
    public void patch(String path, HttpHandler handler) {
        addRoute(new Route(Methods.PATCH, path, handler));
    }
    
    /**
     * Add DELETE route
     */
    public void delete(String path, HttpHandler handler) {
        addRoute(new Route(Methods.DELETE, path, handler));
    }
    
    /**
     * Add OPTIONS route (for CORS)
     */
    public void options(String path, HttpHandler handler) {
        addRoute(new Route(Methods.OPTIONS, path, handler));
    }
    
    /**
     * Get the Undertow routing handler
     */
    public HttpHandler getHandler() {
        return routingHandler;
    }
    
    /**
     * Get all registered routes
     */
    public List<Route> getRoutes() {
        return List.copyOf(routes);
    }
}
