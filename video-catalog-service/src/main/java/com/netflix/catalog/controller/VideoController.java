package com.netflix.catalog.controller;

import com.netflix.catalog.dto.VideoDto;
import com.netflix.catalog.entity.Category;
import com.netflix.catalog.entity.Video;
import com.netflix.catalog.repository.CategoryRepository;
import com.netflix.catalog.service.VideoService;
import com.netflix.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;
    private final CategoryRepository categoryRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Video> createVideo(@RequestBody VideoDto.CreateRequest request) {
        return ApiResponse.success(videoService.createVideo(request), "Video created");
    }

    @GetMapping("/{id}")
    public ApiResponse<Video> getVideo(@PathVariable String id) {
        return ApiResponse.success(videoService.getVideo(id), "Video found");
    }

    @GetMapping
    public ApiResponse<Page<Video>> listVideos(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.success(videoService.listVideos(pageable), "Videos retrieved");
    }

    @GetMapping("/genre/{genre}")
    public ApiResponse<Page<Video>> getVideosByGenre(
            @PathVariable String genre,
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.success(videoService.getVideosByGenre(genre, pageable), "Videos by genre");
    }
    
    @GetMapping("/genre")
    public ApiResponse<Page<Video>> getVideosByGenreParam(
            @RequestParam String genreId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.success(videoService.getVideosByGenre(genreId, pageable), "Videos by genre");
    }

    @PutMapping("/{id}")
    public ApiResponse<Video> updateVideo(
            @PathVariable String id,
            @RequestBody VideoDto.UpdateRequest request) {
        return ApiResponse.success(videoService.updateVideo(id, request), "Video updated");
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVideo(@PathVariable String id) {
        videoService.deleteVideo(id);
    }

    @GetMapping("/categories")
    public ApiResponse<List<Category>> listCategories() {
        return ApiResponse.success(categoryRepository.findAll(), "Categories retrieved");
    }
    
    @GetMapping("/genres")
    public ApiResponse<List<Category>> listGenres() {
        return ApiResponse.success(categoryRepository.findAll(), "Genres retrieved");
    }
    
    @GetMapping("/browse")
    public ApiResponse<List<VideoDto.VideoRow>> getBrowseRows() {
        return ApiResponse.success(videoService.getBrowseRows(), "Browse rows retrieved");
    }
    
    @GetMapping("/trending")
    public ApiResponse<List<Video>> getTrending(@RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.success(videoService.getTrending(limit), "Trending videos retrieved");
    }
    
    @GetMapping("/new-releases")
    public ApiResponse<List<Video>> getNewReleases(@RequestParam(defaultValue = "20") int limit) {
        return ApiResponse.success(videoService.getNewReleases(limit), "New releases retrieved");
    }
    
    @GetMapping("/top-10")
    public ApiResponse<List<Video>> getTop10() {
        return ApiResponse.success(videoService.getTop10(), "Top 10 videos retrieved");
    }
    
    @PostMapping("/{id}/progress")
    public ApiResponse<Void> updateProgress(
            @PathVariable String id,
            @RequestBody VideoDto.ProgressRequest request) {
        videoService.updateProgress(id, request);
        return ApiResponse.success(null, "Progress updated");
    }
    
    @GetMapping("/{id}/progress")
    public ApiResponse<VideoDto.ProgressResponse> getProgress(@PathVariable String id) {
        return ApiResponse.success(videoService.getProgress(id), "Progress retrieved");
    }
}
