package com.netflix.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiRequest {
    private String type; // "recommendation", "description", "moderation", "sentiment", "semantic_search"
    private String content;
    private String[] inputs; // For arrays
    private String videoId;
    private String userId;
    private int topK; // For recommendations
}
