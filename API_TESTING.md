# Looped Marketplace API Testing Guide

## Base URL
```
http://localhost:8080
```

## Authentication Flow

### 1. Register User
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "password": "password123",
    "username": "johndoe",
    "phoneNumber": "+254712345678",
    "gender": "Male"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Registration successful. Please check your email to verify your account.",
  "userId": 1,
  "verificationToken": "uuid-token-here"
}
```

### 2. Verify Email
```bash
curl -X POST http://localhost:8080/api/v1/auth/verify-email \
  -H "Content-Type: application/json" \
  -d '{
    "token": "uuid-token-from-registration"
  }'
```

### 3. Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "userId": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "emailVerified": true,
    "role": "user"
  }
}
```

**Save the accessToken for subsequent requests!**

---

## Item Management

### 1. Create Item
```bash
curl -X POST http://localhost:8080/api/v1/items \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "title": "iPhone 12 Pro - Excellent Condition",
    "description": "Barely used iPhone 12 Pro, 256GB, Pacific Blue. Comes with original box and accessories.",
    "price": "65000",
    "currencyCode": "KES",
    "condition": "Excellent",
    "categoryId": 1,
    "locationId": 1,
    "isNegotiable": true
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Item created successfully",
  "item": {
    "itemId": 1,
    "title": "iPhone 12 Pro - Excellent Condition",
    "description": "Barely used iPhone 12 Pro...",
    "price": 65000,
    "currencyCode": "KES",
    "condition": "Excellent",
    "status": "available",
    "isNegotiable": true,
    "viewCount": 0,
    "favoriteCount": 0,
    "seller": {
      "sellerId": 1,
      "name": "John Doe",
      "rating": 0.0
    }
  }
}
```

### 2. Get Item by ID
```bash
curl http://localhost:8080/api/v1/items/1
```

**Response:**
```json
{
  "success": true,
  "item": {
    "itemId": 1,
    "title": "iPhone 12 Pro - Excellent Condition",
    "price": 65000,
    "seller": {
      "sellerId": 1,
      "name": "John Doe",
      "rating": 0.0
    }
  },
  "images": []
}
```

### 3. Update Item
```bash
curl -X PUT http://localhost:8080/api/v1/items/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "title": "iPhone 12 Pro - Price Reduced!",
    "price": "60000"
  }'
```

### 4. Delete Item
```bash
curl -X DELETE http://localhost:8080/api/v1/items/1 \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

### 5. List All Items (with pagination)
```bash
curl "http://localhost:8080/api/v1/items?page=1&pageSize=20"
```

**Response:**
```json
{
  "success": true,
  "items": [
    {
      "itemId": 1,
      "title": "iPhone 12 Pro",
      "price": 65000
    }
  ],
  "page": 1,
  "pageSize": 20,
  "count": 1
}
```

### 6. Get My Items
```bash
curl http://localhost:8080/api/v1/items/my \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

### 7. Search Items
```bash
curl "http://localhost:8080/api/v1/items/search?q=iphone&page=1&pageSize=20"
```

### 8. List Items by Seller
```bash
curl "http://localhost:8080/api/v1/items/seller/1?page=1&pageSize=20"
```

### 9. List Items by Category
```bash
curl "http://localhost:8080/api/v1/items/category/1?page=1&pageSize=20"
```

### 10. Add Image to Item
```bash
curl -X POST http://localhost:8080/api/v1/items/1/images \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "imageUrl": "https://example.com/images/iphone-front.jpg",
    "isPrimary": true
  }'
```

---

## Item Conditions

Valid condition values:
- `New`
- `Excellent`
- `Good`
- `Fair`
- `Poor`

## Item Status

Valid status values:
- `available` - Item is available for sale
- `sold` - Item has been sold
- `reserved` - Item is reserved
- `unavailable` - Item is temporarily unavailable

---

## Testing Workflow

### Complete Flow: Register → Create Item → Search

```bash
# 1. Register
REGISTER_RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane@example.com",
    "password": "password123",
    "username": "janesmith"
  }')

echo "Register Response: $REGISTER_RESPONSE"

# Extract verification token
TOKEN=$(echo $REGISTER_RESPONSE | grep -o '"verificationToken":"[^"]*"' | cut -d'"' -f4)

# 2. Verify Email
curl -X POST http://localhost:8080/api/v1/auth/verify-email \
  -H "Content-Type: application/json" \
  -d "{\"token\": \"$TOKEN\"}"

# 3. Login
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "jane@example.com",
    "password": "password123"
  }')

echo "Login Response: $LOGIN_RESPONSE"

# Extract access token
ACCESS_TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)

# 4. Create Item
curl -X POST http://localhost:8080/api/v1/items \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -d '{
    "title": "MacBook Pro 2021",
    "description": "M1 Pro chip, 16GB RAM, 512GB SSD",
    "price": "150000",
    "currencyCode": "KES",
    "condition": "Excellent",
    "isNegotiable": true
  }'

# 5. Search for the item
curl "http://localhost:8080/api/v1/items/search?q=macbook"

# 6. Get my items
curl http://localhost:8080/api/v1/items/my \
  -H "Authorization: Bearer $ACCESS_TOKEN"
```

---

## Error Responses

### 400 Bad Request
```json
{
  "success": false,
  "message": "Title is required"
}
```

### 401 Unauthorized
```json
{
  "status": false,
  "message": "Unauthorized",
  "data": null,
  "error": "Unauthorized"
}
```

### 404 Not Found
```json
{
  "success": false,
  "message": "Item not found"
}
```

### 500 Internal Server Error
```json
{
  "status": false,
  "message": "Failed to create item",
  "data": null,
  "error": "Failed to create item"
}
```

---

## Pagination

All list endpoints support pagination:
- `page` - Page number (default: 1)
- `pageSize` - Items per page (default: 20, max: 100)

Example:
```bash
curl "http://localhost:8080/api/v1/items?page=2&pageSize=50"
```

---

## Authentication Headers

Protected endpoints require JWT token:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

Token expires in 15 minutes. Use refresh token to get new access token:
```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_REFRESH_TOKEN"
  }'
```

---

## Health Check

```bash
curl http://localhost:8080/api/v1/health
```

**Response:**
```json
{
  "status": "healthy",
  "timestamp": "2025-12-18T10:30:00Z",
  "uptime": 3600,
  "engines": {
    "AuthEngine": "available",
    "EmailEngine": "available",
    "RouterEngine": "available"
  }
}
```

---

## CORS

CORS is enabled for:
- Origins: `http://localhost:5173`, `http://localhost:3000`
- Methods: `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`
- Headers: `Content-Type`, `Authorization`

Configure in `application.xml`:
```xml
<cors>
    <enabled type="clear-text">true</enabled>
    <allowedOrigins type="clear-text">http://localhost:5173,http://localhost:3000</allowedOrigins>
</cors>
```
