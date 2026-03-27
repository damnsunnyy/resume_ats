package com.ats.ats.service;

import com.ats.ats.service.ai.LlmClient;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiService {

    private final LlmClient llmClient;

    public AiService(LlmClient llmClient) {
        this.llmClient = llmClient;
    }

    /**
     * Legacy method for backward compatibility
     */
    public int scoreResume(String resumeText, String jobDesc) {
        int score = 0;
        if (resumeText.toLowerCase().contains("java")) score += 20;
        if (resumeText.toLowerCase().contains("spring")) score += 20;
        if (resumeText.toLowerCase().contains("mysql")) score += 20;
        if (resumeText.toLowerCase().contains("project")) score += 20;
        if (resumeText.length() > 1000) score += 20;
        return Math.min(score, 100);
    }

    /**
     * Legacy method for backward compatibility
     */
    public String feedback(int score) {
        if (score > 80) return "Excellent resume with strong keyword match.";
        if (score > 60) return "Good resume but needs more relevant skills.";
        return "Resume needs improvement and better formatting.";
    }

    /**
     * Extract skills from resume text using LLM
     * @param resumeText The resume content
     * @return List of skills extracted from the resume
     */
    public List<String> extractSkills(String resumeText) {
        String prompt = "Extract all technical skills from this resume and return them as a comma-separated list. " +
                       "Only include programming languages, frameworks, tools, and technologies. " +
                       "Resume: " + resumeText.substring(0, Math.min(resumeText.length(), 2000));
        
        String response = llmClient.ask(prompt);
        
        // Parse the comma-separated skills
        return Arrays.stream(response.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Generate detailed explanation of resume-job match
     * @param resumeText The resume content
     * @param jobDescription The job description
     * @return Detailed explanation of the match
     */
    public String generateExplanation(String resumeText, String jobDescription) {
        String prompt = String.format(
            "You are an ATS (Applicant Tracking System) expert. Analyze the resume against the job description and provide:\n" +
            "1. Overall match percentage (just the number)\n" +
            "2. Key strengths of the candidate\n" +
            "3. Missing skills or gaps\n" +
            "4. Recommendations for improvement\n\n" +
            "Resume:\n%s\n\n" +
            "Job Description:\n%s\n\n" +
            "Provide your analysis in a clear, structured format.",
            resumeText.substring(0, Math.min(resumeText.length(), 2000)),
            jobDescription.substring(0, Math.min(jobDescription.length(), 1000))
        );
        
        return llmClient.ask(prompt);
    }
}

