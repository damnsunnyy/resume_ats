package com.ats.ats.service.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class LlmClient {

    private final WebClient webClient;
    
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
            String requestBody = String.format(
                "{\"model\": \"gpt-3.5-turbo\", \"messages\": [{\"role\": \"user\", \"content\": \"%s\"}], \"temperature\": 0.7}",
                prompt.replace("\"", "\\\"").replace("\n", "\\n")
            );
            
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
            // Extract content from OpenAI chat response
            int contentIndex = response.indexOf("\"content\":");
            if (contentIndex == -1) {
                return generateDummyResponse("");
            }
            
            String contentPart = response.substring(contentIndex + 10);
            int start = contentPart.indexOf("\"");
            int end = contentPart.indexOf("\"", start + 1);
            
            if (start == -1 || end == -1) {
                return generateDummyResponse("");
            }
            
            return contentPart.substring(start + 1, end);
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

