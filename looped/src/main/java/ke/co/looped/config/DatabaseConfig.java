package ke.co.looped.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import ke.co.looped.util.Logger;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Database configuration and connection pool management
 */
public class DatabaseConfig {
    private static final Logger logger = Logger.getLogger(DatabaseConfig.class);
    private static HikariDataSource dataSource;
    
    /**
     * Initialize database connection pool
     */
    public static void initialize() {
        if (dataSource != null) {
            logger.warn("Database already initialized");
            return;
        }
        
        try {
            HikariConfig config = new HikariConfig();
            
            String host = AppConfig.get("database.host", "localhost");
            String port = AppConfig.get("database.port", "5432");
            String dbName = AppConfig.get("database.name", "looped");
            String user = AppConfig.get("database.user", "postgres");
            String password = AppConfig.get("database.password", "5432");
            int poolSize = AppConfig.getInt("database.pool.size", 10);
            int minIdle = AppConfig.getInt("database.pool.minIdle", 2);
            long connectionTimeout = AppConfig.getLong("database.pool.connectionTimeout", 30000);
            long idleTimeout = AppConfig.getLong("database.pool.idleTimeout", 600000);
            long maxLifetime = AppConfig.getLong("database.pool.maxLifetime", 1800000);
            
            String jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s", host, port, dbName);
            
            // Log configuration (password is encrypted if marked as such)
            logger.infoClearText("Database host: {}", host);
            logger.infoClearText("Database port: {}", port);
            logger.infoClearText("Database name: {}", dbName);
            logger.infoClearText("Database user: {}", user);
            
            if (AppConfig.isEncrypted("database.password")) {
                logger.infoEncrypted("Database password: {}", "[ENCRYPTED]");
            } else {
                logger.infoSecure("Database password: {}", password);
            }
            
            logger.infoClearText("Connection pool size: {}", poolSize);
            
            config.setJdbcUrl(jdbcUrl);
            config.setUsername(user);
            config.setPassword(password);
            config.setMaximumPoolSize(poolSize);
            config.setMinimumIdle(minIdle);
            config.setConnectionTimeout(connectionTimeout);
            config.setIdleTimeout(idleTimeout);
            config.setMaxLifetime(maxLifetime);
            config.setAutoCommit(true);
            
            // Connection test query
            config.setConnectionTestQuery("SELECT 1");
            
            // Disable HikariCP's own logging
            config.setRegisterMbeans(false);
            
            dataSource = new HikariDataSource(config);
            
            // Test connection
            try (Connection conn = dataSource.getConnection()) {
                logger.info("Database connection pool initialized successfully");
                logger.info("Connected to: {}", jdbcUrl);
            }
            
        } catch (Exception e) {
            logger.error("Failed to initialize database: {}", e.getMessage(), e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }
    
    /**
     * Get database connection from pool
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("Database not initialized");
        }
        return dataSource.getConnection();
    }
    
    /**
     * Get data source
     */
    public static DataSource getDataSource() {
        return dataSource;
    }
    
    /**
     * Shutdown database connection pool
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            logger.info("Shutting down database connection pool");
            dataSource.close();
            dataSource = null;
        }
    }
    
    /**
     * Check if database is available
     */
    public static boolean isAvailable() {
        if (dataSource == null) return false;
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(5);
        } catch (SQLException e) {
            return false;
        }
    }
}
