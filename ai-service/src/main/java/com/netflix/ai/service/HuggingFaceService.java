package com.netflix.ai.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * HuggingFace Inference API Service - Real Implementation
 * 
 * HOW TO GET YOUR HUGGINGFACE API KEY:
 * 1. Go to https://huggingface.co/
 * 2. Click "Sign Up" (top right) or "Login" if you have an account
 * 3. After login, click your profile icon (top right)
 * 4. Select "Settings" from dropdown
 * 5. Click "Access Tokens" in left sidebar
 * 6. Click "New token" button
 * 7. Give it a name (e.g., "netflix-ai-service")
 * 8. Select "Read" permission (free tier is enough)
 * 9. Click "Generate token"
 * 10. Copy the token (starts with "hf_")
 * 11. Add to application.yml: huggingface.api-key: YOUR_TOKEN
 *     OR set environment variable: HUGGINGFACE_API_KEY=YOUR_TOKEN
 * 
 * Requirements: 7.1, 7.2, 7.3, 7.4, 7.5
 */
@Service
@Slf4j
public class HuggingFaceService {

    @Value("${huggingface.api-key:}")
    private String apiKey;

    @Value("${huggingface.endpoint:https://api-inference.huggingface.co/models}")
    private String endpoint;
    
    @Value("${huggingface.timeout:30}")
    private int timeoutSeconds;
    
    @Value("${huggingface.use-real-api:true}")
    private boolean useRealApi;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    // Cache for embeddings to avoid repeated API calls
    private final Map<String, double[]> embeddingsCache = new ConcurrentHashMap<>();

    // Free HuggingFace models (no payment required)
    private static final String EMBEDDINGS_MODEL = "sentence-transformers/all-MiniLM-L6-v2";
    private static final String SENTIMENT_MODEL = "distilbert-base-uncased-finetuned-sst-2-english";
    private static final String CLASSIFICATION_MODEL = "facebook/bart-large-mnli";

    public HuggingFaceService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }
    
    @PostConstruct
    public void init() {
        if (apiKey != null && !apiKey.isEmpty()) {
            log.info("✅ HuggingFace API configured with key: {}...", apiKey.substring(0, Math.min(10, apiKey.length())));
        } else {
            log.warn("⚠️ HuggingFace API key not configured - will use mock implementations");
        }
    }
    
    /**
     * Check if real API is available
     */
    public boolean isApiConfigured() {
        return apiKey != null && !apiKey.isEmpty() && useRealApi;
    }

    /**
     * Generate semantic embeddings for text (Requirements: 7.1, 7.2)
     * Model: sentence-transformers/all-MiniLM-L6-v2 (384 dimensions)
     */
    public double[] getEmbeddings(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new double[384];
        }
        
        // Check cache first
        String cacheKey = text.trim().toLowerCase();
        if (embeddingsCache.containsKey(cacheKey)) {
            log.debug("Returning cached embeddings for: {}", text.substring(0, Math.min(30, text.length())));
            return embeddingsCache.get(cacheKey);
        }
        
        if (isApiConfigured()) {
            try {
                double[] embeddings = callEmbeddingsApiReal(text);
                embeddingsCache.put(cacheKey, embeddings);
                log.info("✅ Generated real embeddings for: {}", text.substring(0, Math.min(30, text.length())));
                return embeddings;
            } catch (Exception e) {
                log.warn("⚠️ HuggingFace API error, using fallback: {}", e.getMessage());
            }
        }
        
        // Fallback to mock (Requirements: 7.5)
        return generateMockEmbeddings(text);
    }

    /**
     * Real HuggingFace Embeddings API call (Requirements: 7.2)
     */
    private double[] callEmbeddingsApiReal(String text) throws Exception {
        String url = endpoint + "/" + EMBEDDINGS_MODEL;
        
        HttpHeaders headers = createHeaders();
        Map<String, Object> body = Map.of("inputs", text);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        
        ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
        
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            JsonNode root = objectMapper.readTree(response.getBody());
            
            // Response format: [0.1, 0.2, ...] - direct array of floats
            if (root.isArray()) {
                double[] embeddings = new double[root.size()];
                for (int i = 0; i < root.size(); i++) {
                    embeddings[i] = root.get(i).asDouble();
                }
                return embeddings;
            }
        }
        
        throw new RuntimeException("Invalid response from HuggingFace embeddings API");
    }

    /**
     * Analyze sentiment of text (Requirements: 7.2, 7.3)
     * Model: distilbert-base-uncased-finetuned-sst-2-english
     * Returns: POSITIVE, NEGATIVE with confidence score
     */
    public Map<String, Object> analyzeSentiment(String text) {
        if (text == null || text.trim().isEmpty()) {
            return createSentimentResult(text, "NEUTRAL", 0.5);
        }
        
        if (isApiConfigured()) {
            try {
                Map<String, Object> result = callSentimentApiReal(text);
                log.info("✅ Analyzed sentiment for: {}", text.substring(0, Math.min(30, text.length())));
                return result;
            } catch (Exception e) {
                log.warn("⚠️ Sentiment API error, using fallback: {}", e.getMessage());
            }
        }
        
        // Fallback to mock (Requirements: 7.5)
        return createSentimentResult(text, getMockSentiment(text), 0.75);
    }
    
    /**
     * Real HuggingFace Sentiment API call (Requirements: 7.3)
     */
    private Map<String, Object> callSentimentApiReal(String text) throws Exception {
        String url = endpoint + "/" + SENTIMENT_MODEL;
        
        HttpHeaders headers = createHeaders();
        Map<String, Object> body = Map.of("inputs", text);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        
        ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
        
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            JsonNode root = objectMapper.readTree(response.getBody());
            
            // Response format: [[{"label": "POSITIVE", "score": 0.99}, {"label": "NEGATIVE", "score": 0.01}]]
            if (root.isArray() && root.size() > 0) {
                JsonNode results = root.get(0);
                if (results.isArray() && results.size() > 0) {
                    // Find highest scoring label
                    String bestLabel = "NEUTRAL";
                    double bestScore = 0.0;
                    
                    for (JsonNode item : results) {
                        String label = item.get("label").asText();
                        double score = item.get("score").asDouble();
                        if (score > bestScore) {
                            bestScore = score;
                            bestLabel = label.toUpperCase();
                        }
                    }
                    
                    return createSentimentResult(text, bestLabel, bestScore);
                }
            }
        }
        
        throw new RuntimeException("Invalid response from HuggingFace sentiment API");
    }

    /**
     * Zero-shot classification (Requirements: 7.3, 7.4)
     * Model: facebook/bart-large-mnli
     * Use case: Classify content into custom categories
     */
    public Map<String, Object> classifyContent(String text, String[] labels) {
        if (text == null || text.trim().isEmpty() || labels == null || labels.length == 0) {
            return createClassificationResult(text, labels != null && labels.length > 0 ? labels[0] : "unknown", new double[]{1.0});
        }
        
        if (isApiConfigured()) {
            try {
                Map<String, Object> result = callClassificationApiReal(text, labels);
                log.info("✅ Classified content: {}", text.substring(0, Math.min(30, text.length())));
                return result;
            } catch (Exception e) {
                log.warn("⚠️ Classification API error, using fallback: {}", e.getMessage());
            }
        }
        
        // Fallback to mock (Requirements: 7.5)
        return createClassificationResult(text, getMockClassification(text, labels), generateMockScores(labels.length));
    }
    
    /**
     * Real HuggingFace Zero-shot Classification API call (Requirements: 7.4)
     */
    private Map<String, Object> callClassificationApiReal(String text, String[] labels) throws Exception {
        String url = endpoint + "/" + CLASSIFICATION_MODEL;
        
        HttpHeaders headers = createHeaders();
        Map<String, Object> body = Map.of(
            "inputs", text,
            "parameters", Map.of("candidate_labels", Arrays.asList(labels))
        );
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        
        ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
        
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            JsonNode root = objectMapper.readTree(response.getBody());
            
            // Response format: {"sequence": "...", "labels": ["action", "comedy"], "scores": [0.8, 0.2]}
            if (root.has("labels") && root.has("scores")) {
                JsonNode labelsNode = root.get("labels");
                JsonNode scoresNode = root.get("scores");
                
                String topLabel = labelsNode.get(0).asText();
                double[] scores = new double[scoresNode.size()];
                for (int i = 0; i < scoresNode.size(); i++) {
                    scores[i] = scoresNode.get(i).asDouble();
                }
                
                return createClassificationResult(text, topLabel, scores);
            }
        }
        
        throw new RuntimeException("Invalid response from HuggingFace classification API");
    }

    /**
     * Calculate semantic similarity between two texts
     * Uses cosine similarity on embeddings
     */
    public double calculateSimilarity(String text1, String text2) {
        try {
            double[] emb1 = getEmbeddings(text1);
            double[] emb2 = getEmbeddings(text2);
            return cosineSimilarity(emb1, emb2);
        } catch (Exception e) {
            log.error("Error calculating similarity: {}", e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Find most similar text from a list
     */
    public String findMostSimilar(String query, List<String> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }
        
        double[] queryEmb = getEmbeddings(query);
        String bestMatch = candidates.get(0);
        double bestScore = -1;
        
        for (String candidate : candidates) {
            double[] candEmb = getEmbeddings(candidate);
            double score = cosineSimilarity(queryEmb, candEmb);
            if (score > bestScore) {
                bestScore = score;
                bestMatch = candidate;
            }
        }
        
        return bestMatch;
    }

    // ==================== Helper Methods ====================
    
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        return headers;
    }
    
    private Map<String, Object> createSentimentResult(String text, String sentiment, double confidence) {
        Map<String, Object> result = new HashMap<>();
        result.put("text", text != null ? text.substring(0, Math.min(100, text.length())) : "");
        result.put("sentiment", sentiment);
        result.put("confidence", confidence);
        return result;
    }
    
    private Map<String, Object> createClassificationResult(String text, String classification, double[] scores) {
        Map<String, Object> result = new HashMap<>();
        result.put("text", text != null ? text.substring(0, Math.min(100, text.length())) : "");
        result.put("classification", classification);
        result.put("scores", scores);
        return result;
    }
    
    private double cosineSimilarity(double[] a, double[] b) {
        if (a.length != b.length) return 0.0;
        
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        
        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        
        if (normA == 0 || normB == 0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
    
    // ==================== Mock Implementations (Fallback) ====================
    
    private double[] generateMockEmbeddings(String text) {
        log.debug("Using mock embeddings for: {}", text.substring(0, Math.min(30, text.length())));
        double[] embeddings = new double[384];
        Random rand = new Random(text.hashCode());
        for (int i = 0; i < embeddings.length; i++) {
            embeddings[i] = (rand.nextDouble() - 0.5) * 2;
        }
        // Normalize
        double norm = Math.sqrt(Arrays.stream(embeddings).map(x -> x * x).sum());
        for (int i = 0; i < embeddings.length; i++) {
            embeddings[i] /= norm;
        }
        return embeddings;
    }

    private String getMockSentiment(String text) {
        String lower = text.toLowerCase();
        String[] positive = {"good", "great", "excellent", "love", "amazing", "perfect", "awesome", "fantastic", "wonderful"};
        String[] negative = {"bad", "terrible", "horrible", "hate", "awful", "poor", "worst", "disappointing", "boring"};
        
        int posCount = 0, negCount = 0;
        for (String word : positive) if (lower.contains(word)) posCount++;
        for (String word : negative) if (lower.contains(word)) negCount++;
        
        if (posCount > negCount) return "POSITIVE";
        if (negCount > posCount) return "NEGATIVE";
        return "NEUTRAL";
    }

    private String getMockClassification(String text, String[] labels) {
        String lower = text.toLowerCase();
        for (String label : labels) {
            if (lower.contains(label.toLowerCase())) {
                return label;
            }
        }
        return labels[0];
    }

    private double[] generateMockScores(int length) {
        double[] scores = new double[length];
        Random rand = new Random();
        double sum = 0;
        for (int i = 0; i < length; i++) {
            scores[i] = rand.nextDouble();
            sum += scores[i];
        }
        for (int i = 0; i < length; i++) {
            scores[i] /= sum;
        }
        Arrays.sort(scores);
        // Reverse to have highest first
        for (int i = 0; i < length / 2; i++) {
            double temp = scores[i];
            scores[i] = scores[length - 1 - i];
            scores[length - 1 - i] = temp;
        }
        return scores;
    }
}
