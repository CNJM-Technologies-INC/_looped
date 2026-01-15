# Configuration Encryption Guide

## Overview

The Config Encryption Engine allows you to encrypt sensitive values in `application.xml` and mark them as `type="encrypted"`.

## XML Configuration Format

### Clear-Text Values
```xml
<database>
    <password type="clear-text">myPassword123</password>
</database>
```

### Encrypted Values
```xml
<database>
    <password type="encrypted">aGVsbG8gd29ybGQ=</password>
</database>
```

## Usage

### 1. Encrypt Entire Config File

This will encrypt ALL values marked as `type="clear-text"` and change them to `type="encrypted"`:

```bash
# Build first
mvn clean package

# Encrypt config file
java -cp target/Main-1.0.0-fat.jar ke.co.looped.util.ConfigEncryptor encrypt src/main/resources/config/application.xml
```

**Output:**
```
Encrypting config file: src/main/resources/config/application.xml
✓ Success: Encrypted 15 values
  Encrypted 15 values
```

### 2. Decrypt Entire Config File

This will decrypt ALL values marked as `type="encrypted"` and change them back to `type="clear-text"`:

```bash
java -cp target/Main-1.0.0-fat.jar ke.co.looped.util.ConfigEncryptor decrypt src/main/resources/config/application.xml
```

### 3. Encrypt a Single Value

Get the encrypted value to manually add to your XML:

```bash
java -cp target/Main-1.0.0-fat.jar ke.co.looped.util.ConfigEncryptor encrypt-value "mySecretPassword123"
```

**Output:**
```
Clear-text: mySecretPassword123
Encrypted:  aGVsbG8gd29ybGQ=

Use this in your XML:
<password type="encrypted">aGVsbG8gd29ybGQ=</password>
```

### 4. Decrypt a Single Value

Decrypt an encrypted value to see the original:

```bash
java -cp target/Main-1.0.0-fat.jar ke.co.looped.util.ConfigEncryptor decrypt-value "aGVsbG8gd29ybGQ="
```

## Workflow

### Development (Clear-Text)

1. Edit `application.xml` with clear-text values:
```xml
<database>
    <password type="clear-text">postgres</password>
</database>
```

2. Run application normally - values are read as-is

### Production (Encrypted)

1. Encrypt the config file:
```bash
java -cp target/Main-1.0.0-fat.jar ke.co.looped.util.ConfigEncryptor encrypt src/main/resources/config/application.xml
```

2. Config file now has encrypted values:
```xml
<database>
    <password type="encrypted">aGVsbG8gd29ybGQ=</password>
</database>
```

3. Run application - values are automatically decrypted when loaded

## Important Notes

### No Blank Lines Added

The encryption engine preserves XML formatting and does NOT add blank lines between variables.

### Encryption Key

The encryption key is defined in `ConfigEncryptionEngine.java`:
```java
private static final String ENCRYPTION_KEY = "LoopedSecretKey16";
```

**⚠️ IMPORTANT:** In production, externalize this key:
- Environment variable
- Separate key file
- Key management service (AWS KMS, Azure Key Vault)

### Which Values to Encrypt

Encrypt these values:
- ✅ Database passwords
- ✅ JWT secrets
- ✅ API keys
- ✅ SMTP passwords
- ✅ Any sensitive credentials

Do NOT encrypt these:
- ❌ Hostnames
- ❌ Port numbers
- ❌ Database names
- ❌ Usernames (usually)
- ❌ Boolean flags

## Example: Full Workflow

### Step 1: Initial Config (Clear-Text)
```xml
<database>
    <host type="clear-text">localhost</host>
    <password type="clear-text">mySecretPassword</password>
</database>
<jwt>
    <secret type="clear-text">myJWTSecret123</secret>
</jwt>
```

### Step 2: Encrypt
```bash
java -cp target/Main-1.0.0-fat.jar ke.co.looped.util.ConfigEncryptor encrypt src/main/resources/config/application.xml
```

### Step 3: Result (Encrypted)
```xml
<database>
    <host type="clear-text">localhost</host>
    <password type="encrypted">xK8vN2pQ5rT...</password>
</database>
<jwt>
    <secret type="encrypted">aB3dF6hJ9k...</secret>
</jwt>
```

### Step 4: Application Reads Config
```java
// AppConfig automatically decrypts encrypted values
String password = AppConfig.get("database.password");
// Returns: "mySecretPassword" (decrypted)

// Check if value is encrypted
boolean isEncrypted = AppConfig.isEncrypted("database.password");
// Returns: true
```

## Logging

When logging encrypted values:

```java
if (AppConfig.isEncrypted("database.password")) {
    logger.infoEncrypted("Database password: {}", "[ENCRYPTED]");
} else {
    logger.infoSecure("Database password: {}", password);
}
```

**Output:**
```
Database password: [ENCRYPTED]
```

## Security Best Practices

1. **Never commit encrypted config to Git** if using a hardcoded key
2. **Externalize encryption key** in production
3. **Use different keys** for dev/staging/prod
4. **Rotate keys** periodically
5. **Encrypt config file** before deploying to production
6. **Keep clear-text config** in local development only

## Troubleshooting

### Decryption Fails

If you see original encrypted value instead of decrypted:
- Check encryption key matches
- Verify value is valid Base64
- Check `type="encrypted"` attribute is set

### Config File Corrupted

If XML becomes invalid:
1. Restore from backup
2. Or decrypt and fix manually
3. Re-encrypt after fixing

### Need to Change Encrypted Value

1. Decrypt config file
2. Edit the clear-text value
3. Re-encrypt config file

Or:

1. Encrypt new value separately
2. Manually replace in XML
3. Keep `type="encrypted"`

---

**Secure your configuration with encryption!**
