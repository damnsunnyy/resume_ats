package com.ats.ats.service.embedding;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EmbeddingService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Value("${openai.api.key:}")
    private String apiKey;

    public EmbeddingService() {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.openai.com")
                .build();
    }

    public List<Double> embed(String text) {
        if (apiKey == null || apiKey.isBlank()) {
            // Return dummy embeddings for testing when no API key
            return generateDummyEmbedding(text);
        }
        
        try {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "input", text,
                    "model", "text-embedding-ada-002"
            ));
            
            String response = webClient.post()
                    .uri("/v1/embeddings")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            return parseEmbeddingResponse(response);
        } catch (Exception e) {
            // Fallback to dummy embeddings on error
            return generateDummyEmbedding(text);
        }
    }

    private List<Double> parseEmbeddingResponse(String response) {
        // Read the structured OpenAI embedding response.
        try {
            JsonNode embedding = objectMapper.readTree(response)
                    .path("data").path(0).path("embedding");
            if (!embedding.isArray() || embedding.isEmpty()) {
                return generateDummyEmbedding("");
            }

            List<Double> values = new ArrayList<>(embedding.size());
            for (JsonNode value : embedding) {
                if (!value.isNumber()) {
                    return generateDummyEmbedding("");
                }
                values.add(value.doubleValue());
            }
            return values;
        } catch (Exception e) {
            return generateDummyEmbedding("");
        }
    }

    private List<Double> generateDummyEmbedding(String text) {
        // Generate a consistent dummy embedding based on text hash
        int hash = text.hashCode();
        java.util.Random random = new java.util.Random(hash);
        return random.doubles(1536).boxed().collect(Collectors.toList());
    }

    public double cosine(List<Double> v1, List<Double> v2) {
        if (v1.size() != v2.size()) {
            throw new IllegalArgumentException("Vectors must have the same dimension");
        }
        
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        for (int i = 0; i < v1.size(); i++) {
            dotProduct += v1.get(i) * v2.get(i);
            norm1 += v1.get(i) * v1.get(i);
            norm2 += v2.get(i) * v2.get(i);
        }
        
        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }
        
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}

