package com.ats.ats.service.matching;

import com.ats.ats.service.embedding.EmbeddingService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatchingService {

    private final EmbeddingService embeddingService;

    public MatchingService(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    /**
     * Computes semantic similarity score between resume and job description
     * @param resumeText The resume content
     * @param jobDescription The job description
     * @return Score from 0-100 representing match percentage
     */
    public double computeSemanticScore(String resumeText, String jobDescription) {
        // Get embeddings for both texts
        List<Double> resumeEmbedding = embeddingService.embed(resumeText);
        List<Double> jobEmbedding = embeddingService.embed(jobDescription);
        
        // Calculate cosine similarity
        double similarity = embeddingService.cosine(resumeEmbedding, jobEmbedding);
        
        // Convert to percentage (0-100)
        // Cosine similarity ranges from -1 to 1, we map to 0-100
        double score = (similarity + 1) * 50;
        
        // Ensure score is within 0-100 range
        return Math.max(0, Math.min(100, score));
    }
}

