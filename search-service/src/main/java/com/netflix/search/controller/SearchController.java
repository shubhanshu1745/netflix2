package com.netflix.search.controller;

import com.netflix.common.dto.ApiResponse;
import com.netflix.search.dto.SearchDto;
import com.netflix.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ApiResponse<SearchDto.SearchResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo,
            @RequestParam(required = false) Double minRating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        SearchDto.SearchRequest request = SearchDto.SearchRequest.builder()
                .query(q)
                .genre(genre)
                .yearFrom(yearFrom)
                .yearTo(yearTo)
                .minRating(minRating)
                .page(page)
                .size(size)
                .build();

        return ApiResponse.success(searchService.search(request), "Search results");
    }
}
