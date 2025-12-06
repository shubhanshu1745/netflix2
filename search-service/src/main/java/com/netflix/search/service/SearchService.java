package com.netflix.search.service;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import com.netflix.search.document.VideoDocument;
import com.netflix.search.dto.SearchDto;
import com.netflix.search.repository.VideoSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightFieldParameters;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final ElasticsearchOperations elasticsearchOperations;
    private final VideoSearchRepository videoSearchRepository;

    /**
     * Search videos with filters and highlighting (Requirements: 8.1, 8.2, 8.3, 8.4, 8.5)
     */
    public SearchDto.SearchResponse search(SearchDto.SearchRequest request) {
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();

        // Full-text search on title and description (Requirements: 8.1)
        if (request.getQuery() != null && !request.getQuery().isEmpty()) {
            boolQuery.must(Query.of(q -> q.multiMatch(m -> m
                    .query(request.getQuery())
                    .fields("title^3", "description^2", "cast", "director")
                    .fuzziness("AUTO"))));
        }

        // Genre filter - support multiple genres (Requirements: 8.2)
        if (request.getGenre() != null && !request.getGenre().isEmpty()) {
            boolQuery.filter(Query.of(q -> q.term(t -> t.field("genres").value(request.getGenre()))));
        }
        
        // Multiple genres filter
        if (request.getGenres() != null && !request.getGenres().isEmpty()) {
            for (String genre : request.getGenres()) {
                boolQuery.filter(Query.of(q -> q.term(t -> t.field("genres").value(genre))));
            }
        }

        // Year range filter (Requirements: 8.3)
        if (request.getYearFrom() != null || request.getYearTo() != null) {
            boolQuery.filter(Query.of(q -> q.range(r -> {
                var range = r.field("releaseYear");
                if (request.getYearFrom() != null) range.gte(co.elastic.clients.json.JsonData.of(request.getYearFrom()));
                if (request.getYearTo() != null) range.lte(co.elastic.clients.json.JsonData.of(request.getYearTo()));
                return range;
            })));
        }

        // Rating filter (Requirements: 8.4)
        if (request.getMinRating() != null) {
            boolQuery.filter(Query.of(q -> q.range(r -> r.field("rating")
                    .gte(co.elastic.clients.json.JsonData.of(request.getMinRating())))));
        }
        
        // Type filter (movie, tv_show, etc.)
        if (request.getType() != null && !request.getType().isEmpty()) {
            boolQuery.filter(Query.of(q -> q.term(t -> t.field("type").value(request.getType()))));
        }

        // Build query with highlighting (Requirements: 8.5)
        NativeQueryBuilder queryBuilder = NativeQuery.builder()
                .withQuery(Query.of(q -> q.bool(boolQuery.build())))
                .withPageable(PageRequest.of(request.getPage(), request.getSize()));
        
        // Add highlighting for search results
        if (request.getQuery() != null && !request.getQuery().isEmpty()) {
            queryBuilder.withHighlightQuery(new HighlightQuery(
                new org.springframework.data.elasticsearch.core.query.highlight.Highlight(
                    List.of(
                        new org.springframework.data.elasticsearch.core.query.highlight.HighlightField("title"),
                        new org.springframework.data.elasticsearch.core.query.highlight.HighlightField("description"),
                        new org.springframework.data.elasticsearch.core.query.highlight.HighlightField("cast")
                    )
                ),
                VideoDocument.class
            ));
        }

        NativeQuery query = queryBuilder.build();
        SearchHits<VideoDocument> hits = elasticsearchOperations.search(query, VideoDocument.class);

        List<SearchDto.SearchResult> results = hits.getSearchHits().stream()
                .map(this::toSearchResult)
                .collect(Collectors.toList());

        int totalPages = (int) Math.ceil((double) hits.getTotalHits() / request.getSize());

        return SearchDto.SearchResponse.builder()
                .results(results)
                .totalHits(hits.getTotalHits())
                .page(request.getPage())
                .totalPages(totalPages)
                .build();
    }
    
    /**
     * Autocomplete suggestions for search (Requirements: 8.5)
     */
    public List<String> getSuggestions(String prefix, int limit) {
        if (prefix == null || prefix.length() < 2) {
            return List.of();
        }
        
        // Use prefix query for autocomplete
        Query prefixQuery = Query.of(q -> q.prefix(p -> p
            .field("title")
            .value(prefix.toLowerCase())
        ));
        
        NativeQuery query = NativeQuery.builder()
                .withQuery(prefixQuery)
                .withPageable(PageRequest.of(0, limit))
                .build();
        
        SearchHits<VideoDocument> hits = elasticsearchOperations.search(query, VideoDocument.class);
        
        return hits.getSearchHits().stream()
                .map(hit -> hit.getContent().getTitle())
                .distinct()
                .limit(limit)
                .collect(Collectors.toList());
    }

    private SearchDto.SearchResult toSearchResult(SearchHit<VideoDocument> hit) {
        VideoDocument doc = hit.getContent();
        return SearchDto.SearchResult.builder()
                .id(doc.getId())
                .title(doc.getTitle())
                .description(doc.getDescription())
                .genres(doc.getGenres())
                .releaseYear(doc.getReleaseYear())
                .rating(doc.getRating())
                .thumbnailUrl(doc.getThumbnailUrl())
                .relevanceScore((double) hit.getScore())
                .highlights(hit.getHighlightFields())
                .build();
    }

    public void indexVideo(VideoDocument document) {
        videoSearchRepository.save(document);
        log.info("Indexed video: {}", document.getId());
    }

    public void deleteVideo(String videoId) {
        videoSearchRepository.deleteById(videoId);
        log.info("Deleted video from index: {}", videoId);
    }
}
