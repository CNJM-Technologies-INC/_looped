# Looped Marketplace - Quick Start Guide

## Prerequisites

- Java 17 or higher
- Maven 3.6.3 or higher
- PostgreSQL 12 or higher
- Node.js 18+ (for frontend, later)

## Step 1: Setup Database

```bash
# Create database
createdb looped

# Or using psql
psql -U postgres
CREATE DATABASE looped;
\q

# Run schema
psql -U postgres -d looped -f looped/src/main/resources/sql/schema.sql

# Seed initial data (includes default admin user)
psql -U postgres -d looped -f looped/src/main/resources/sql/seed.sql
```

## Step 2: Configure Application

Edit `looped/src/main/resources/config/application.properties`:

```properties
# Database Configuration
db.host=localhost
db.port=5432
db.name=looped
db.user=postgres
db.password=YOUR_PASSWORD_HERE

# Server Configuration
server.host=0.0.0.0
server.port=8080

# JWT Configuration (CHANGE IN PRODUCTION!)
jwt.secret=CHANGE_THIS_SECRET_IN_PRODUCTION_USE_LONG_RANDOM_STRING
```

## Step 3: Build Application

```bash
cd looped

# Clean and compile
mvn clean compile

# Package (creates fat JAR)
mvn package
```

## Step 4: Run Application

```bash
# Run the fat JAR
java -jar target/Main-fat.jar
```

You should see:
```
============================================================
LOOPED MARKETPLACE - Starting
============================================================
[INFO] Loading configuration...
[INFO] Initializing database...
[INFO] Database connection pool initialized successfully
[INFO] Connected to: jdbc:postgresql://localhost:5432/looped
[INFO] Initializing engines...
[INFO] Registering engine: RouterEngine
[INFO] Engine RouterEngine initialized successfully
[INFO] Starting HTTP server...
============================================================
LOOPED MARKETPLACE - Ready
Server running on http://0.0.0.0:8080
============================================================
```

## Step 5: Test Endpoints

### Health Check
```bash
curl http://localhost:8080/api/v1/health
```

Expected response:
```json
{
  "status": true,
  "data": {
    "status": "ok",
    "time": "2025-12-17T14:30:00+03:00",
    "database": "connected",
    "engines": {
      "RouterEngine": true
    }
  },
  "error": null
}
```

### API Info
```bash
curl http://localhost:8080/
```

Expected response:
```json
{
  "status": true,
  "message": "Looped Marketplace API",
  "version": "1.0.0"
}
```

## Default Admin User

The seed data creates a default admin user:

- **Username**: `admin`
- **Email**: `admin@looped.co.ke`
- **Password**: `admin123`

**⚠️ IMPORTANT**: Change this password in production!

## Troubleshooting

### Database Connection Failed
```
Error: Database initialization failed
```

**Solution**:
1. Check PostgreSQL is running: `pg_isready`
2. Verify database exists: `psql -l | grep looped`
3. Check credentials in `application.properties`
4. Test connection: `psql -U postgres -d looped -c "SELECT 1;"`

### Port Already in Use
```
Error: Address already in use
```

**Solution**:
1. Change port in `application.properties`: `server.port=8081`
2. Or kill process using port 8080:
   ```bash
   # Find process
   lsof -i :8080
   # Kill it
   kill -9 <PID>
   ```

### Compilation Errors
```
Error: Cannot find symbol
```

**Solution**:
1. Clean Maven cache: `mvn clean`
2. Update dependencies: `mvn dependency:resolve`
3. Verify Java version: `java -version` (should be 17+)

## Next Steps

### Phase 2: Authentication
Once Phase 2 is implemented, you'll be able to:
- Register new users
- Login with email/password
- Verify email addresses
- Manage user profiles

### Phase 3: Marketplace
Once Phase 3 is implemented, you'll be able to:
- List items for sale
- Browse marketplace
- Search and filter items
- Upload item images

### Phase 4: Escrow & Sales
Once Phase 4 is implemented, you'll be able to:
- Initiate purchases
- Admin manages escrow
- Buyer confirms receipt
- Complete sales

## Development Mode

### Hot Reload (Manual)
```bash
# Terminal 1: Watch for changes and recompile
mvn compile

# Terminal 2: Restart application
java -jar target/Main-fat.jar
```

### Debug Mode
```bash
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005 -jar target/Main-fat.jar
```

Then attach your IDE debugger to port 5005.

## Project Structure

```
looped/
├── src/main/java/ke/co/looped/
│   ├── Main.java                    # Entry point
│   ├── core/                        # Core engine infrastructure
│   ├── engines/                     # All engines
│   ├── api/handlers/                # API handlers
│   ├── config/                      # Configuration
│   └── util/                        # Utilities
├── src/main/resources/
│   ├── sql/                         # Database schemas
│   ├── config/                      # Config files
│   └── schemas/                     # JSON schemas (future)
├── pom.xml                          # Maven config
└── README.md                        # Documentation
```

## Useful Commands

```bash
# Compile only
mvn compile

# Run tests
mvn test

# Package without tests
mvn package -DskipTests

# Clean everything
mvn clean

# View dependency tree
mvn dependency:tree

# Check for updates
mvn versions:display-dependency-updates
```

## Configuration Reference

### Server
- `server.host` - Bind address (default: 0.0.0.0)
- `server.port` - HTTP port (default: 8080)

### Database
- `db.host` - PostgreSQL host
- `db.port` - PostgreSQL port
- `db.name` - Database name
- `db.user` - Database user
- `db.password` - Database password
- `db.pool.size` - Connection pool size (default: 10)

### Security
- `jwt.secret` - JWT signing secret (CHANGE IN PRODUCTION!)
- `jwt.expiry.access` - Access token expiry in seconds (default: 900 = 15 min)
- `jwt.expiry.refresh` - Refresh token expiry in seconds (default: 604800 = 7 days)
- `security.bcrypt.rounds` - BCrypt rounds (default: 10)

### CORS
- `cors.enabled` - Enable CORS (default: true)
- `cors.allowed.origins` - Allowed origins (default: *)
- `cors.allowed.methods` - Allowed methods
- `cors.allowed.headers` - Allowed headers

### Engines
- `engine.audit.enabled` - Enable audit logging (default: true)
- `engine.email.enabled` - Enable email engine (default: true)
- `engine.sms.enabled` - Enable SMS engine (default: false)
- `engine.ai.enabled` - Enable AI engine (default: false)

## Support

For issues or questions:
1. Check `IMPLEMENTATION_STATUS.md` for current status
2. Review `looped/README.md` for detailed documentation
3. Check logs in console output

---

**Happy Coding!** 🚀
