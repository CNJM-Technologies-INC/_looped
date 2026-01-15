package ke.co.looped.api.handlers;

import io.undertow.server.HttpHandler;
import ke.co.looped.domain.categories.Category;
import ke.co.looped.domain.categories.CategoryRepository;
import ke.co.looped.util.HTTP;
import ke.co.looped.util.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Category Handler
 * Handles category listing and management
 */
public class CategoryHandler {
    private static final Logger logger = Logger.getLogger(CategoryHandler.class);
    private final CategoryRepository categoryRepository;
    
    public CategoryHandler(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }
    
    /**
     * GET /api/v1/categories - List all categories
     */
    public HttpHandler list() {
        return exchange -> {
            try {
                List<Category> categories = categoryRepository.findAll();
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("categories", categories);
                response.put("count", categories.size());
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to list categories", e);
                HTTP.sendError(exchange, 500, "Failed to list categories");
            }
        };
    }
    
    /**
     * GET /api/v1/categories/root - List root categories
     */
    public HttpHandler listRoot() {
        return exchange -> {
            try {
                List<Category> categories = categoryRepository.findRootCategories();
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("categories", categories);
                response.put("count", categories.size());
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (Exception e) {
                logger.error("Failed to list root categories", e);
                HTTP.sendError(exchange, 500, "Failed to list root categories");
            }
        };
    }
    
    /**
     * GET /api/v1/categories/{id} - Get category by ID
     */
    public HttpHandler getById() {
        return exchange -> {
            try {
                String categoryIdStr = HTTP.getPathParam(exchange, "id");
                if (categoryIdStr == null) {
                    HTTP.sendError(exchange, 400, "Category ID is required");
                    return;
                }
                
                int categoryId = Integer.parseInt(categoryIdStr);
                Category category = categoryRepository.findById(categoryId);
                
                if (category == null) {
                    HTTP.sendError(exchange, 404, "Category not found");
                    return;
                }
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("category", category);
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid category ID");
            } catch (Exception e) {
                logger.error("Failed to get category", e);
                HTTP.sendError(exchange, 500, "Failed to get category");
            }
        };
    }
    
    /**
     * GET /api/v1/categories/{id}/subcategories - Get subcategories
     */
    public HttpHandler getSubcategories() {
        return exchange -> {
            try {
                String categoryIdStr = HTTP.getPathParam(exchange, "id");
                if (categoryIdStr == null) {
                    HTTP.sendError(exchange, 400, "Category ID is required");
                    return;
                }
                
                int categoryId = Integer.parseInt(categoryIdStr);
                List<Category> subcategories = categoryRepository.findByParent(categoryId);
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("categories", subcategories);
                response.put("count", subcategories.size());
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid category ID");
            } catch (Exception e) {
                logger.error("Failed to get subcategories", e);
                HTTP.sendError(exchange, 500, "Failed to get subcategories");
            }
        };
    }
    
    /**
     * POST /api/v1/admin/categories - Create category (admin only)
     */
    public HttpHandler create() {
        return exchange -> {
            try {
                com.google.gson.JsonObject body = ke.co.looped.util.HTTP.parseJsonBody(exchange);
                
                String name = ke.co.looped.util.JSON.getString(body, "name");
                String description = ke.co.looped.util.JSON.getString(body, "description");
                Integer parentId = ke.co.looped.util.JSON.getInt(body, "parentId");
                String iconUrl = ke.co.looped.util.JSON.getString(body, "iconUrl");
                Integer displayOrder = ke.co.looped.util.JSON.getInt(body, "displayOrder");
                
                if (name == null || name.trim().isEmpty()) {
                    HTTP.sendError(exchange, 400, "Category name is required");
                    return;
                }
                
                Category category = new Category();
                category.setName(name.trim());
                category.setDescription(description);
                category.setParentId(parentId);
                category.setIconUrl(iconUrl);
                category.setDisplayOrder(displayOrder != null ? displayOrder : 0);
                
                Category created = categoryRepository.create(category);
                if (created == null) {
                    HTTP.sendError(exchange, 500, "Failed to create category");
                    return;
                }
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Category created successfully");
                response.put("category", created);
                
                HTTP.sendJson(exchange, 201, response);
                
            } catch (Exception e) {
                logger.error("Failed to create category", e);
                HTTP.sendError(exchange, 500, "Failed to create category");
            }
        };
    }
    
    /**
     * PUT /api/v1/admin/categories/{id} - Update category (admin only)
     */
    public HttpHandler update() {
        return exchange -> {
            try {
                String categoryIdStr = HTTP.getPathParam(exchange, "id");
                if (categoryIdStr == null) {
                    HTTP.sendError(exchange, 400, "Category ID is required");
                    return;
                }
                
                int categoryId = Integer.parseInt(categoryIdStr);
                Category existing = categoryRepository.findById(categoryId);
                if (existing == null) {
                    HTTP.sendError(exchange, 404, "Category not found");
                    return;
                }
                
                com.google.gson.JsonObject body = ke.co.looped.util.HTTP.parseJsonBody(exchange);
                
                String name = ke.co.looped.util.JSON.getString(body, "name");
                String description = ke.co.looped.util.JSON.getString(body, "description");
                Integer parentId = ke.co.looped.util.JSON.getInt(body, "parentId");
                String iconUrl = ke.co.looped.util.JSON.getString(body, "iconUrl");
                Integer displayOrder = ke.co.looped.util.JSON.getInt(body, "displayOrder");
                
                if (name != null) existing.setName(name.trim());
                if (description != null) existing.setDescription(description);
                if (parentId != null) existing.setParentId(parentId);
                if (iconUrl != null) existing.setIconUrl(iconUrl);
                if (displayOrder != null) existing.setDisplayOrder(displayOrder);
                
                boolean updated = categoryRepository.update(existing);
                if (!updated) {
                    HTTP.sendError(exchange, 500, "Failed to update category");
                    return;
                }
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Category updated successfully");
                response.put("category", categoryRepository.findById(categoryId));
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid category ID");
            } catch (Exception e) {
                logger.error("Failed to update category", e);
                HTTP.sendError(exchange, 500, "Failed to update category");
            }
        };
    }
    
    /**
     * DELETE /api/v1/admin/categories/{id} - Delete category (admin only)
     */
    public HttpHandler delete() {
        return exchange -> {
            try {
                String categoryIdStr = HTTP.getPathParam(exchange, "id");
                if (categoryIdStr == null) {
                    HTTP.sendError(exchange, 400, "Category ID is required");
                    return;
                }
                
                int categoryId = Integer.parseInt(categoryIdStr);
                boolean deleted = categoryRepository.delete(categoryId);
                
                if (!deleted) {
                    HTTP.sendError(exchange, 404, "Category not found or already deleted");
                    return;
                }
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Category deleted successfully");
                
                HTTP.sendJson(exchange, 200, response);
                
            } catch (NumberFormatException e) {
                HTTP.sendError(exchange, 400, "Invalid category ID");
            } catch (Exception e) {
                logger.error("Failed to delete category", e);
                HTTP.sendError(exchange, 500, "Failed to delete category");
            }
        };
    }
}
