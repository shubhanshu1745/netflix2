package com.netflix.catalog.controller;

import com.netflix.catalog.dto.AdminCategoryDto;
import com.netflix.catalog.service.AdminCategoryService;
import com.netflix.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Admin Category Controller - Provides CRUD operations for category management.
 * 
 * Endpoints:
 * - GET /api/v1/admin/categories - List categories with video counts
 * - POST /api/v1/admin/categories - Create category
 * - GET /api/v1/admin/categories/{id} - Get category by ID
 * - PUT /api/v1/admin/categories/{id} - Update category
 * - DELETE /api/v1/admin/categories/{id} - Delete category
 * 
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.5
 */
@RestController
@RequestMapping("/api/v1/admin/categories")
@RequiredArgsConstructor
@Slf4j
public class AdminCategoryController {

    private final AdminCategoryService adminCategoryService;

    /**
     * List all categories with video counts.
     * Requirements: 5.1
     */
    @GetMapping
    public ApiResponse<AdminCategoryDto.CategoryListResponse> listCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        log.info("Admin listing categories - page: {}, size: {}", page, size);
        return ApiResponse.success(
                adminCategoryService.listCategories(page, size, sortBy, sortDir),
                "Categories retrieved successfully"
        );
    }

    /**
     * Get category by ID.
     */
    @GetMapping("/{id}")
    public ApiResponse<AdminCategoryDto.CategoryResponse> getCategory(@PathVariable String id) {
        log.info("Admin getting category: {}", id);
        return ApiResponse.success(
                adminCategoryService.getCategory(id),
                "Category retrieved successfully"
        );
    }

    /**
     * Create a new category.
     * Requirements: 5.2
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AdminCategoryDto.CategoryResponse> createCategory(
            @RequestBody AdminCategoryDto.CreateRequest request) {
        log.info("Admin creating category: {}", request.getName());
        return ApiResponse.success(
                adminCategoryService.createCategory(request),
                "Category created successfully"
        );
    }

    /**
     * Update an existing category.
     * Requirements: 5.3
     */
    @PutMapping("/{id}")
    public ApiResponse<AdminCategoryDto.CategoryResponse> updateCategory(
            @PathVariable String id,
            @RequestBody AdminCategoryDto.UpdateRequest request) {
        log.info("Admin updating category: {}", id);
        return ApiResponse.success(
                adminCategoryService.updateCategory(id, request),
                "Category updated successfully"
        );
    }

    /**
     * Delete a category.
     * Requirements: 5.4, 5.5
     * 
     * @param id Category ID
     * @param force If true, delete even if category has associated videos
     */
    @DeleteMapping("/{id}")
    public ApiResponse<AdminCategoryDto.DeleteResponse> deleteCategory(
            @PathVariable String id,
            @RequestParam(defaultValue = "false") boolean force) {
        log.info("Admin deleting category: {}, force: {}", id, force);
        return ApiResponse.success(
                adminCategoryService.deleteCategory(id, force),
                "Category deletion processed"
        );
    }
}
