package ke.co.looped;

import io.undertow.Undertow;
import io.undertow.server.HttpHandler;
import io.undertow.server.HttpServerExchange;
import io.undertow.util.Headers;
import ke.co.looped.api.handlers.AdminHandler;
import ke.co.looped.api.handlers.AuthHandler;
import ke.co.looped.api.handlers.CategoryHandler;
import ke.co.looped.api.handlers.DisputeHandler;
import ke.co.looped.api.handlers.HealthHandler;
import ke.co.looped.api.handlers.ItemHandler;
import ke.co.looped.api.handlers.SaleHandler;
import ke.co.looped.config.AppConfig;
import ke.co.looped.config.DatabaseConfig;
import ke.co.looped.core.EngineRegistry;
import ke.co.looped.domain.categories.CategoryRepository;
import ke.co.looped.domain.disputes.DisputeRepository;
import ke.co.looped.domain.disputes.DisputeService;
import ke.co.looped.domain.items.ItemRepository;
import ke.co.looped.domain.items.ItemService;
import ke.co.looped.domain.sales.SaleRepository;
import ke.co.looped.domain.sales.SaleService;
import ke.co.looped.domain.users.UserRepository;
import ke.co.looped.domain.users.UserService;
import ke.co.looped.engines.ai.AiEngine;
import ke.co.looped.engines.analytics.AnalyticsEngine;
import ke.co.looped.engines.auth.AuthEngine;
import ke.co.looped.engines.config.ConfigEngine;
import ke.co.looped.engines.email.EmailEngine;
import ke.co.looped.engines.router.RouterEngine;
import ke.co.looped.engines.logging.LoggingEngine;
import ke.co.looped.engines.sms.SmsEngine;
import ke.co.looped.util.Logger;

/**
 * Main application entry point
 * Bootstraps Undertow server and initializes all engines
 */
public class Main {
    private static final Logger logger = Logger.getLogger(Main.class);
    private static Undertow server;
    
    public static void main(String[] args) {
        try {
            // Load configuration FIRST (before any logging)
            AppConfig.load();
            
            // Initialize logging engine
            LoggingEngine loggingEngine = LoggingEngine.getInstance();
            loggingEngine.initialize();
            
            logger.info("=".repeat(60));
            logger.info("LOOPED MARKETPLACE - Starting");
            logger.info("=".repeat(60));
            
            // Initialize database
            logger.info("Initializing database...");
            DatabaseConfig.initialize();
            
            // Initialize engines
            logger.info("Initializing engines...");
            initializeEngines();
            
            // Start HTTP server
            logger.info("Starting HTTP server...");
            startServer();
            
            // Add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(Main::shutdown));
            
            logger.info("=".repeat(60));
            logger.info("LOOPED MARKETPLACE - Ready");
            logger.info("Server running on http://{}:{}", 
                AppConfig.get("server.host", "0.0.0.0"),
                AppConfig.get("server.port", "8080"));
            logger.info("=".repeat(60));
            
        } catch (Exception e) {
            logger.error("Failed to start application", e);
            System.exit(1);
        }
    }
    
    /**
     * Initialize all engines
     */
    private static void initializeEngines() {
        // Config Engine
        ConfigEngine configEngine = new ConfigEngine();
        EngineRegistry.register(configEngine);
        
        // Auth Engine
        AuthEngine authEngine = new AuthEngine();
        EngineRegistry.register(authEngine);
        
        // Email Engine
        EmailEngine emailEngine = new EmailEngine();
        EngineRegistry.register(emailEngine);
        
        // SMS Engine
        SmsEngine smsEngine = new SmsEngine();
        EngineRegistry.register(smsEngine);
        
        // AI Engine
        AiEngine aiEngine = new AiEngine();
        EngineRegistry.register(aiEngine);
        
        // Analytics Engine
        AnalyticsEngine analyticsEngine = new AnalyticsEngine();
        EngineRegistry.register(analyticsEngine);
        
        // Router Engine
        RouterEngine routerEngine = new RouterEngine();
        EngineRegistry.register(routerEngine);
        
        // Register routes
        registerRoutes(routerEngine, authEngine, configEngine, analyticsEngine);
    }
    
    /**
     * Register all application routes
     */
    private static void registerRoutes(RouterEngine router, AuthEngine authEngine, 
                                      ConfigEngine configEngine, AnalyticsEngine analyticsEngine) {
        // Initialize services
        UserRepository userRepository = new UserRepository();
        UserService userService = new UserService(userRepository, authEngine);
        AuthHandler authHandler = new AuthHandler(userService);
        
        ItemRepository itemRepository = new ItemRepository();
        ItemService itemService = new ItemService(itemRepository);
        ItemHandler itemHandler = new ItemHandler(itemService, authEngine);
        
        CategoryRepository categoryRepository = new CategoryRepository();
        CategoryHandler categoryHandler = new CategoryHandler(categoryRepository);
        
        SaleRepository saleRepository = new SaleRepository();
        SaleService saleService = new SaleService(saleRepository, itemRepository);
        SaleHandler saleHandler = new SaleHandler(saleService, authEngine);
        
        DisputeRepository disputeRepository = new DisputeRepository();
        DisputeService disputeService = new DisputeService(disputeRepository, saleRepository);
        DisputeHandler disputeHandler = new DisputeHandler(disputeService, authEngine);
        
        AdminHandler adminHandler = new AdminHandler(authEngine, configEngine, analyticsEngine);
        
        // Health check
        router.get("/api/v1/health", new HealthHandler());
        
        // Authentication routes
        router.post("/api/v1/auth/register", authHandler.register());
        router.post("/api/v1/auth/login", authHandler.login());
        router.post("/api/v1/auth/refresh", authHandler.refresh());
        router.post("/api/v1/auth/logout", authHandler.logout());
        router.post("/api/v1/auth/verify-email", authHandler.verifyEmail());
        router.post("/api/v1/auth/request-phone-verification", authHandler.requestPhoneVerification());
        router.post("/api/v1/auth/verify-phone", authHandler.verifyPhone());
        
        // Item routes
        router.post("/api/v1/items", itemHandler.create());
        router.get("/api/v1/items", itemHandler.list());
        router.get("/api/v1/items/my", itemHandler.myItems());
        router.get("/api/v1/items/search", itemHandler.search());
        router.get("/api/v1/items/seller/{sellerId}", itemHandler.listBySeller());
        router.get("/api/v1/items/category/{categoryId}", itemHandler.listByCategory());
        router.get("/api/v1/items/{id}", itemHandler.getById());
        router.put("/api/v1/items/{id}", itemHandler.update());
        router.delete("/api/v1/items/{id}", itemHandler.delete());
        router.post("/api/v1/items/{id}/images", itemHandler.addImage());
        
        // Category routes
        router.get("/api/v1/categories", categoryHandler.list());
        router.get("/api/v1/categories/root", categoryHandler.listRoot());
        router.get("/api/v1/categories/{id}", categoryHandler.getById());
        router.get("/api/v1/categories/{id}/subcategories", categoryHandler.getSubcategories());
        
        // Admin category routes
        router.post("/api/v1/admin/categories", categoryHandler.create());
        router.put("/api/v1/admin/categories/{id}", categoryHandler.update());
        router.delete("/api/v1/admin/categories/{id}", categoryHandler.delete());
        
        // Sale routes
        router.post("/api/v1/sales/checkout", saleHandler.checkout());
        router.get("/api/v1/sales/{id}", saleHandler.getById());
        router.post("/api/v1/sales/{id}/ship", saleHandler.markShipped());
        router.post("/api/v1/sales/{id}/confirm-delivery", saleHandler.confirmDelivery());
        router.post("/api/v1/sales/{id}/cancel", saleHandler.cancel());
        router.get("/api/v1/sales/purchases", saleHandler.getPurchases());
        router.get("/api/v1/sales/sales", saleHandler.getSales());
        
        // Dispute routes
        router.post("/api/v1/disputes", disputeHandler.raise());
        router.get("/api/v1/disputes/{id}", disputeHandler.getById());
        router.post("/api/v1/disputes/{id}/evidence", disputeHandler.addEvidence());
        router.post("/api/v1/disputes/{id}/resolve", disputeHandler.resolve());
        router.get("/api/v1/disputes/my", disputeHandler.myDisputes());
        
        // Admin routes
        router.get("/api/v1/admin/dashboard", adminHandler.dashboard());
        router.get("/api/v1/admin/analytics/sellers", adminHandler.sellerAnalytics());
        router.get("/api/v1/admin/analytics/inactive-sellers", adminHandler.inactiveSellers());
        router.get("/api/v1/admin/analytics/categories", adminHandler.categoryAnalytics());
        router.get("/api/v1/admin/config", adminHandler.getConfig());
        router.get("/api/v1/admin/config/{key}", adminHandler.getConfigValue());
        router.put("/api/v1/admin/config/{key}", adminHandler.updateConfig());
        router.delete("/api/v1/admin/config/{key}", adminHandler.resetConfig());
        router.post("/api/v1/admin/config/reset-all", adminHandler.resetAllConfig());
        
        // CORS preflight for all routes
        router.options("/api/v1/*", exchange -> {
            addCorsHeaders(exchange);
            exchange.setStatusCode(200);
            exchange.endExchange();
        });
        
        // Root endpoint
        router.get("/", exchange -> {
            exchange.getResponseHeaders().put(Headers.CONTENT_TYPE, "application/json");
            exchange.getResponseSender().send(
                "{\"status\":true,\"message\":\"Looped Marketplace API\",\"version\":\"1.0.0\"}"
            );
        });
    }
    
    /**
     * Start Undertow HTTP server
     */
    private static void startServer() {
        String host = AppConfig.get("server.host", "0.0.0.0");
        int port = AppConfig.getInt("server.port", 8080);
        
        RouterEngine routerEngine = (RouterEngine) EngineRegistry.get("RouterEngine");
        if (routerEngine == null || !routerEngine.isAvailable()) {
            throw new RuntimeException("RouterEngine not available");
        }
        
        // Wrap router with CORS middleware
        HttpHandler handler = exchange -> {
            addCorsHeaders(exchange);
            routerEngine.getHandler().handleRequest(exchange);
        };
        
        server = Undertow.builder()
                .addHttpListener(port, host)
                .setHandler(handler)
                .build();
        
        server.start();
    }
    
    /**
     * Add CORS headers to response
     */
    private static void addCorsHeaders(HttpServerExchange exchange) {
        if (AppConfig.getBoolean("cors.enabled", true)) {
            String allowedOrigins = AppConfig.get("cors.allowed.origins", "*");
            String allowedMethods = AppConfig.get("cors.allowed.methods", "GET,POST,PUT,PATCH,DELETE,OPTIONS");
            String allowedHeaders = AppConfig.get("cors.allowed.headers", "Content-Type,Authorization");
            
            exchange.getResponseHeaders().put(new io.undertow.util.HttpString("Access-Control-Allow-Origin"), allowedOrigins);
            exchange.getResponseHeaders().put(new io.undertow.util.HttpString("Access-Control-Allow-Methods"), allowedMethods);
            exchange.getResponseHeaders().put(new io.undertow.util.HttpString("Access-Control-Allow-Headers"), allowedHeaders);
            exchange.getResponseHeaders().put(new io.undertow.util.HttpString("Access-Control-Max-Age"), "3600");
        }
    }
    
    /**
     * Graceful shutdown
     */
    private static void shutdown() {
        logger.info("=".repeat(60));
        logger.info("LOOPED MARKETPLACE - Shutting down");
        logger.info("=".repeat(60));
        
        // Stop HTTP server
        if (server != null) {
            logger.info("Stopping HTTP server...");
            server.stop();
        }
        
        // Shutdown engines
        logger.info("Shutting down engines...");
        EngineRegistry.shutdownAll();
        
        // Shutdown database
        logger.info("Shutting down database...");
        DatabaseConfig.shutdown();
        
        logger.info("=".repeat(60));
        logger.info("LOOPED MARKETPLACE - Stopped");
        logger.info("=".repeat(60));
    }
} 
