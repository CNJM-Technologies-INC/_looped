package ke.co.looped.engines.router;

import io.undertow.server.HttpHandler;
import io.undertow.util.HttpString;

/**
 * Represents a single route in the application
 */
public class Route {
    private final HttpString method;
    private final String path;
    private final HttpHandler handler;
    private final boolean requiresAuth;
    
    public Route(HttpString method, String path, HttpHandler handler) {
        this(method, path, handler, false);
    }
    
    public Route(HttpString method, String path, HttpHandler handler, boolean requiresAuth) {
        this.method = method;
        this.path = path;
        this.handler = handler;
        this.requiresAuth = requiresAuth;
    }
    
    public HttpString getMethod() {
        return method;
    }
    
    public String getPath() {
        return path;
    }
    
    public HttpHandler getHandler() {
        return handler;
    }
    
    public boolean requiresAuth() {
        return requiresAuth;
    }
    
    @Override
    public String toString() {
        return method + " " + path + (requiresAuth ? " [AUTH]" : "");
    }
}
