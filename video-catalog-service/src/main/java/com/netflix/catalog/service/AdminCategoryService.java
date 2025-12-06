package com.netflix.catalog.service;

import com.netflix.catalog.dto.AdminCategoryDto;
import com.netflix.catalog.entity.Category;
import com.netflix.catalog.repository.CategoryRepository;
import com.netflix.catalog.repository.VideoRepository;
import com.netflix.common.exception.BadRequestException;
import com.netflix.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Admin Category Service - Handles category management operations.
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.5
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminCategoryService {

    private final CategoryRepository categoryRepository;
    private final VideoRepository videoRepository;

    /**
     * List all categories with video counts.
     * Requirements: 5.1
     */
    @Transactional(readOnly = true)
    public AdminCategoryDto.CategoryListResponse listCategories(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") 
                ? Sort.by(sortBy).descending() 
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Category> categoryPage = categoryRepository.findAll(pageable);
        
        List<AdminCategoryDto.CategoryResponse> categories = categoryPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        
        return AdminCategoryDto.CategoryListResponse.builder()
                .categories(categories)
                .totalCount(categoryPage.getTotalElements())
                .page(page)
                .pageSize(size)
                .totalPages(categoryPage.getTotalPages())
                .build();
    }


    /**
     * Get a single category by ID.
     */
    @Transactional(readOnly = true)
    public AdminCategoryDto.CategoryResponse getCategory(String id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return mapToResponse(category);
    }

    /**
     * Create a new category.
     * Requirements: 5.2
     */
    @Transactional
    public AdminCategoryDto.CategoryResponse createCategory(AdminCategoryDto.CreateRequest request) {
        // Validate name is not empty
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new BadRequestException("Category name is required");
        }
        
        // Check for duplicate name
        if (categoryRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new BadRequestException("Category with name '" + request.getName() + "' already exists");
        }
        
        Category category = Category.builder()
                .id(UUID.randomUUID().toString())
                .name(request.getName().trim())
                .description(request.getDescription())
                .build();
        
        Category saved = categoryRepository.save(category);
        log.info("Created category: {} ({})", saved.getName(), saved.getId());
        
        return mapToResponse(saved);
    }

    /**
     * Update an existing category.
     * Requirements: 5.3
     */
    @Transactional
    public AdminCategoryDto.CategoryResponse updateCategory(String id, AdminCategoryDto.UpdateRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        
        // Validate name if provided
        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            // Check for duplicate name (excluding current category)
            if (categoryRepository.existsByNameIgnoreCaseAndIdNot(request.getName().trim(), id)) {
                throw new BadRequestException("Category with name '" + request.getName() + "' already exists");
            }
            category.setName(request.getName().trim());
        }
        
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }
        
        Category saved = categoryRepository.save(category);
        log.info("Updated category: {} ({})", saved.getName(), saved.getId());
        
        return mapToResponse(saved);
    }

    /**
     * Delete a category.
     * Requirements: 5.4, 5.5
     * Returns information about affected videos.
     */
    @Transactional
    public AdminCategoryDto.DeleteResponse deleteCategory(String id, boolean force) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        
        // Count videos using this category/genre
        String genreJson = "[\"" + category.getName() + "\"]";
        long videoCount = videoRepository.countByGenre(genreJson);
        
        if (videoCount > 0 && !force) {
            log.warn("Attempted to delete category {} with {} associated videos", id, videoCount);
            return AdminCategoryDto.DeleteResponse.builder()
                    .id(id)
                    .name(category.getName())
                    .affectedVideos(videoCount)
                    .deleted(false)
                    .message("Category has " + videoCount + " associated videos. Use force=true to delete anyway.")
                    .build();
        }
        
        categoryRepository.delete(category);
        log.info("Deleted category: {} ({}), affected videos: {}", category.getName(), id, videoCount);
        
        return AdminCategoryDto.DeleteResponse.builder()
                .id(id)
                .name(category.getName())
                .affectedVideos(videoCount)
                .deleted(true)
                .message("Category deleted successfully")
                .build();
    }

    /**
     * Get video count for a category.
     */
    @Transactional(readOnly = true)
    public long getVideoCount(String categoryName) {
        String genreJson = "[\"" + categoryName + "\"]";
        return videoRepository.countByGenre(genreJson);
    }

    private AdminCategoryDto.CategoryResponse mapToResponse(Category category) {
        String genreJson = "[\"" + category.getName() + "\"]";
        long videoCount = videoRepository.countByGenre(genreJson);
        
        return AdminCategoryDto.CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .videoCount(videoCount)
                .createdAt(category.getCreatedAt())
                .build();
    }
}
