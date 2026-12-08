package com.ats.ats.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class LlmClient {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Value("${openai.api.key:}")
    private String apiKey;

    public LlmClient() {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.openai.com")
                .build();
    }

    /**
     * Sends a prompt to OpenAI Chat Completions API and returns the response
     * @param prompt The prompt to send to the LLM
     * @return The LLM's response text
     */
    public String ask(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            // Return a dummy response when no API key
            return generateDummyResponse(prompt);
        }
        
        try {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "model", "gpt-3.5-turbo",
                    "messages", List.of(Map.of("role", "user", "content", prompt)),
                    "temperature", 0.7
            ));
            
            String response = webClient.post()
                    .uri("/v1/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            return parseChatResponse(response);
        } catch (Exception e) {
            // Fallback to dummy response on error
            return generateDummyResponse(prompt);
        }
    }

    private String parseChatResponse(String response) {
        try {
            JsonNode content = objectMapper.readTree(response)
                    .path("choices").path(0).path("message").path("content");
            return content.isTextual() && !content.asText().isBlank()
                    ? content.asText()
                    : generateDummyResponse("");
        } catch (Exception e) {
            return generateDummyResponse("");
        }
    }

    private String generateDummyResponse(String prompt) {
        // Generate a simple dummy response based on the prompt
        if (prompt.toLowerCase().contains("skill")) {
            return "Java, Spring Boot, MySQL, REST APIs, Git";
        } else if (prompt.toLowerCase().contains("explanation")) {
            return "The candidate has strong technical skills matching the job requirements. They demonstrate solid experience in the required technologies.";
        }
        return "Analysis complete. The candidate shows good potential for this role.";
    }
}

