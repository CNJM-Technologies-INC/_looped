# Looped Marketplace

A high-performance, engine-driven marketplace platform for second-hand items with built-in escrow system.

## Architecture

### Core Philosophy
- **Engine-Driven**: Everything is built as reusable, config-driven engines
- **Fail-Safe**: App continues running even if individual engines fail
- **Schema-Driven**: Tables, forms, cards, and reports defined via JSON schemas
- **Framework-Free**: No Spring, no magic - explicit control over everything

### Technology Stack
- **Backend**: Java 17 + Undertow HTTP Server
- **Frontend**: SvelteKit 2 + Svelte 5
- **Database**: PostgreSQL
- **Security**: JWT + BCrypt

## Project Structure

```
looped/                                 # Java Backend
├── src/main/java/ke/co/looped/
│   ├── Main.java                       # Application entry point
│   ├── core/                           # Core engine infrastructure
│   │   ├── Engine.java                 # Base engine interface
│   │   ├── EngineRegistry.java         # Engine lifecycle management
│   │   ├── EngineResult.java           # Standard result wrapper
│   │   └── EngineException.java        # Engine exceptions
│   ├── engines/                        # All engines
│   │   └── router/                     # HTTP routing engine
│   ├── api/handlers/                   # API endpoint handlers
│   ├── config/                         # Configuration management
│   └── util/                           # Utilities (JSON, HTTP)
├── src/main/resources/
│   ├── sql/                            # Database schemas
│   ├── config/                         # Application config
│   └── schemas/                        # JSON schemas (future)
└── pom.xml

looped-ui/                              # Svelte Frontend
├── src/
│   ├── lib/engines/                    # UI engines (future)
│   ├── routes/                         # SvelteKit routes
│   └── app.html
└── package.json
```

## Phase 1 Complete ✅

### What's Built
1. **Core Infrastructure**
   - Engine interface and registry
   - Fail-safe result wrappers
   - Undertow HTTP server
   - Database connection pool (HikariCP)
   - Configuration management

2. **Router Engine**
   - HTTP routing with path parameters
   - Method-based routing (GET, POST, PUT, PATCH, DELETE, OPTIONS)
   - CORS support
   - 404 fallback handling

3. **Utilities**
   - JSON serialization (Gson)
   - HTTP helpers (request/response)
   - Configuration loader

4. **Database Schema**
   - Complete marketplace schema
   - Users, items, categories, sales
   - Escrow system
   - Dispute management
   - Audit logs
   - Receipts

5. **API Endpoints**
   - `GET /` - API info
   - `GET /api/v1/health` - Health check with engine status

## Running the Application

### Prerequisites
- Java 17+
- Maven 3.6.3+
- PostgreSQL 12+

### Setup Database
```bash
# Create database
createdb looped

# Run schema
psql -d looped -f src/main/resources/sql/schema.sql

# Seed initial data
psql -d looped -f src/main/resources/sql/seed.sql
```

### Configure
Edit `src/main/resources/config/application.properties`:
```properties
db.host=localhost
db.port=5432
db.name=looped
db.user=postgres
db.password=your_password
```

### Build & Run
```bash
# Compile
mvn clean compile

# Package
mvn package

# Run
java -jar target/Main-fat.jar
```

Server starts on `http://localhost:8080`

### Test Endpoints
```bash
# Health check
curl http://localhost:8080/api/v1/health

# API info
curl http://localhost:8080/
```

## Next Steps (Phase 2)

### Auth Engine
- JWT generation and validation
- Password hashing (BCrypt)
- Session management
- Email verification
- Phone verification (SMS)

### Email Engine
- SMTP client
- Template rendering
- Async email queue
- Verification emails

### User Management
- Registration endpoint
- Login endpoint
- Profile management
- Email/phone verification flow

## Design Principles

### 1. Graceful Degradation
Every engine implements:
```java
public interface Engine {
    boolean isAvailable();           // Health check
    EngineResult execute(Request r); // Never throws
    void shutdown();                 // Graceful cleanup
}
```

If an engine fails, the app continues with degraded functionality.

### 2. Schema-Driven
Define once in JSON, works everywhere:
- **Tables**: Column types, sorting, filtering, pagination
- **Forms**: Field types, validation, conditional logic
- **Cards**: Layout, data mapping, actions
- **Reports**: Queries, formatting, export options

### 3. Engine Isolation
Engines are:
- **Independent**: Can be developed/tested separately
- **Reusable**: Work across projects
- **Pluggable**: Enable/disable via config
- **Fail-safe**: Never crash the app

## Configuration

### Engine Control
Enable/disable engines in `application.properties`:
```properties
engine.audit.enabled=true
engine.email.enabled=true
engine.sms.enabled=false
engine.ai.enabled=false
```

### Security
```properties
jwt.secret=CHANGE_THIS_IN_PRODUCTION
jwt.expiry.access=900        # 15 minutes
jwt.expiry.refresh=604800    # 7 days
security.bcrypt.rounds=10
```

### CORS
```properties
cors.enabled=true
cors.allowed.origins=http://localhost:5173
cors.allowed.methods=GET,POST,PUT,PATCH,DELETE,OPTIONS
cors.allowed.headers=Content-Type,Authorization
```

## Database Schema Highlights

### Escrow System
- Admin holds payment until buyer confirms receipt
- Dispute resolution with evidence upload
- Immutable audit trail

### Key Tables
- `users` - User accounts with email/phone verification
- `items` - Marketplace listings with images
- `sales` - Transaction records
- `escrow_transactions` - Payment escrow
- `disputes` - Dispute management
- `receipts` - Immutable sale receipts
- `audit_logs` - Complete audit trail

## Development Guidelines

### Adding a New Engine
1. Create engine class implementing `Engine` interface
2. Register in `Main.java`: `EngineRegistry.register(new YourEngine())`
3. Add config in `application.properties`
4. Engine automatically appears in health check

### Adding a New Endpoint
1. Create handler in `api/handlers/`
2. Register route in `Main.registerRoutes()`:
```java
router.get("/api/v1/your-endpoint", new YourHandler());
```

### Adding a New Schema
1. Create JSON file in `src/main/resources/schemas/`
2. Engine automatically loads and processes it

## License
Proprietary - CNJM Technologies INC

## Author
James Mwangi Njenga (Camresh)
