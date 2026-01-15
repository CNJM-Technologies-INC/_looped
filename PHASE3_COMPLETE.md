# Phase 3 Complete - Items & Categories Management

## What We Built

### ✅ Items Management System
- **Item Domain Model** - Complete item representation with seller info
- **ItemImage Model** - Support for multiple images per item
- **ItemRepository** - Full CRUD with search, pagination, filtering
- **ItemService** - Business logic with ownership validation
- **ItemHandler** - REST API endpoints with JWT authentication

### ✅ Category Management System
- **Category Domain Model** - Hierarchical category structure
- **CategoryRepository** - Category CRUD with parent-child relationships
- **CategoryHandler** - REST API for category browsing

### ✅ API Endpoints

#### Items
- `POST /api/v1/items` - Create new item (authenticated)
- `GET /api/v1/items` - List all items (paginated)
- `GET /api/v1/items/{id}` - Get item by ID
- `PUT /api/v1/items/{id}` - Update item (authenticated, owner only)
- `DELETE /api/v1/items/{id}` - Delete item (authenticated, owner only)
- `GET /api/v1/items/my` - Get current user's items (authenticated)
- `GET /api/v1/items/search?q={query}` - Search items
- `GET /api/v1/items/seller/{sellerId}` - List items by seller
- `GET /api/v1/items/category/{categoryId}` - List items by category
- `POST /api/v1/items/{id}/images` - Add image to item (authenticated)

#### Categories
- `GET /api/v1/categories` - List all categories
- `GET /api/v1/categories/root` - List root categories
- `GET /api/v1/categories/{id}` - Get category by ID
- `GET /api/v1/categories/{id}/subcategories` - Get subcategories

## Features Implemented

### 1. Item Creation
```json
POST /api/v1/items
Authorization: Bearer <token>
{
  "title": "iPhone 12 Pro - Excellent Condition",
  "description": "Barely used iPhone 12 Pro, 256GB, Pacific Blue",
  "price": "65000",
  "currencyCode": "KES",
  "condition": "Excellent",
  "categoryId": 1,
  "locationId": 1,
  "isNegotiable": true
}
```

**Response:**
```json
{
  "success": true,
  "message": "Item created successfully",
  "item": {
    "itemId": 1,
    "title": "iPhone 12 Pro - Excellent Condition",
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
    },
    "category": {
      "categoryId": 1,
      "name": "Electronics"
    }
  }
}
```

### 2. Item Search
```bash
GET /api/v1/items/search?q=iphone&page=1&pageSize=20
```

**Features:**
- Case-insensitive search
- Searches in title and description
- Pagination support
- Only shows available items

### 3. Item Filtering
- By seller: `/api/v1/items/seller/{sellerId}`
- By category: `/api/v1/items/category/{categoryId}`
- My items: `/api/v1/items/my` (authenticated)

### 4. Image Management
```json
POST /api/v1/items/1/images
Authorization: Bearer <token>
{
  "imageUrl": "https://example.com/images/iphone-front.jpg",
  "isPrimary": true
}
```

**Features:**
- Multiple images per item
- Primary image designation
- Display order management
- Ownership validation

### 5. View Tracking
- Automatic view count increment on item view
- Useful for analytics and trending items

### 6. Ownership Validation
- Only item owner can update/delete
- Enforced at service layer
- Returns 403 if unauthorized

## Item Conditions

Valid values:
- `New` - Brand new, never used
- `Excellent` - Like new, minimal wear
- `Good` - Used, good condition
- `Fair` - Used, some wear
- `Poor` - Heavy wear, functional

## Item Status

Valid values:
- `available` - Available for sale
- `sold` - Item has been sold
- `reserved` - Reserved by buyer
- `unavailable` - Temporarily unavailable

## Category Structure

Categories support hierarchical structure:
```
Electronics (root)
├── Phones
│   ├── Android
│   └── iPhone
├── Laptops
└── Tablets

Fashion (root)
├── Men's Clothing
├── Women's Clothing
└── Accessories
```

## Pagination

All list endpoints support pagination:
- `page` - Page number (default: 1, min: 1)
- `pageSize` - Items per page (default: 20, min: 1, max: 100)

Example:
```bash
GET /api/v1/items?page=2&pageSize=50
```

Response includes:
```json
{
  "success": true,
  "items": [...],
  "page": 2,
  "pageSize": 50,
  "count": 50
}
```

## Security Features

### 1. JWT Authentication
Protected endpoints require valid JWT token:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 2. Ownership Validation
```java
// Check ownership before update/delete
if (!item.getSellerId().equals(userId)) {
    return error("You don't have permission");
}
```

### 3. Soft Deletes
Items are never physically deleted:
```sql
UPDATE items SET is_deleted = TRUE WHERE item_id = ?
```

### 4. Input Validation
- Title required (non-empty)
- Description required (non-empty)
- Price must be positive
- Condition must be valid enum value

## Database Schema

### Items Table
```sql
CREATE TABLE items (
    item_id SERIAL PRIMARY KEY,
    seller_id INTEGER REFERENCES users(user_id),
    category_id INTEGER REFERENCES categories(category_id),
    location_id INTEGER REFERENCES locations(location_id),
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    price NUMERIC(15,2) NOT NULL,
    currency_code TEXT DEFAULT 'KES',
    condition TEXT NOT NULL,
    status TEXT DEFAULT 'available',
    view_count INTEGER DEFAULT 0,
    favorite_count INTEGER DEFAULT 0,
    is_featured BOOLEAN DEFAULT FALSE,
    is_negotiable BOOLEAN DEFAULT FALSE,
    featured_until TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Item Images Table
```sql
CREATE TABLE item_images (
    image_id SERIAL PRIMARY KEY,
    item_id INTEGER REFERENCES items(item_id),
    image_url TEXT NOT NULL,
    display_order INTEGER DEFAULT 0,
    is_primary BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Categories Table
```sql
CREATE TABLE categories (
    category_id SERIAL PRIMARY KEY,
    name TEXT UNIQUE NOT NULL,
    description TEXT,
    parent_id INTEGER REFERENCES categories(category_id),
    icon_url TEXT,
    display_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## File Structure

```
looped/
├── src/main/java/ke/co/looped/
│   ├── Main.java                                    # Updated with item & category routes
│   ├── domain/
│   │   ├── items/
│   │   │   ├── Item.java                            # Item model
│   │   │   ├── ItemImage.java                       # Item image model
│   │   │   ├── ItemRepository.java                  # Item database access
│   │   │   └── ItemService.java                     # Item business logic
│   │   └── categories/
│   │       ├── Category.java                        # Category model
│   │       └── CategoryRepository.java              # Category database access
│   └── api/handlers/
│       ├── ItemHandler.java                         # Item REST endpoints
│       └── CategoryHandler.java                     # Category REST endpoints
└── API_TESTING.md                                   # Complete API testing guide

Total: 30 Java files, ~5,500 lines of code
```

## Testing Examples

### Complete Workflow: Create & Search Item

```bash
# 1. Login
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }')

ACCESS_TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)

# 2. Create Item
curl -X POST http://localhost:8080/api/v1/items \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -d '{
    "title": "MacBook Pro 2021 M1",
    "description": "16GB RAM, 512GB SSD, excellent condition",
    "price": "150000",
    "currencyCode": "KES",
    "condition": "Excellent",
    "isNegotiable": true
  }'

# 3. Search for item
curl "http://localhost:8080/api/v1/items/search?q=macbook"

# 4. Get my items
curl http://localhost:8080/api/v1/items/my \
  -H "Authorization: Bearer $ACCESS_TOKEN"

# 5. List all categories
curl http://localhost:8080/api/v1/categories
```

## Key Design Decisions

### 1. Fail-Safe Architecture
Every operation returns success/failure response:
```java
Map<String, Object> response = new HashMap<>();
response.put("success", true/false);
response.put("message", "...");
response.put("data", ...);
```

### 2. Ownership Enforcement
All update/delete operations validate ownership:
```java
if (!item.getSellerId().equals(userId)) {
    return error("Permission denied");
}
```

### 3. Soft Deletes
Items are marked as deleted, never removed:
- Preserves data integrity
- Enables audit trails
- Allows recovery if needed

### 4. View Tracking
Automatic view count increment:
- Helps identify popular items
- Useful for analytics
- Non-blocking operation

### 5. Image Management
Flexible image system:
- Multiple images per item
- Primary image designation
- Display order control
- URL-based (no file upload yet)

### 6. Search Optimization
Case-insensitive search with ILIKE:
```sql
WHERE (title ILIKE ? OR description ILIKE ?)
```

### 7. Pagination Limits
Enforced limits prevent abuse:
- Max page size: 100
- Default page size: 20
- Min page: 1

## What's Working

- ✅ Item CRUD operations
- ✅ JWT authentication on protected endpoints
- ✅ Ownership validation
- ✅ Search with pagination
- ✅ Filter by seller/category
- ✅ Image management
- ✅ View tracking
- ✅ Category browsing
- ✅ Hierarchical categories
- ✅ Soft deletes
- ✅ Input validation

## Performance Features

### 1. Database Indexes
```sql
CREATE INDEX idx_items_seller ON items(seller_id);
CREATE INDEX idx_items_category ON items(category_id);
CREATE INDEX idx_items_status ON items(status);
CREATE INDEX idx_items_created ON items(created_at DESC);
```

### 2. Efficient Queries
- JOIN with users for seller info
- JOIN with categories for category names
- Single query for item with related data

### 3. Pagination
- LIMIT/OFFSET for efficient data retrieval
- Prevents loading entire dataset

## Next Steps (Phase 4)

### Escrow System
- Sale creation
- Payment tracking
- Buyer confirmation
- Dispute handling
- Receipt generation

### WhatsApp Integration
- Checkout redirect
- Prefilled message with item details
- Seller contact info

### File Upload
- Image upload engine
- File validation
- Storage management
- Thumbnail generation

---

**Phase 3 Complete! Full items and categories management with search, filtering, and authentication.**
