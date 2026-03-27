package com.ats.ats.controller;

import com.ats.ats.entity.AtsScore;
import com.ats.ats.repository.AtsScoreRepository;
import com.ats.ats.service.*;
import com.ats.ats.service.ai.LlmClient;
import com.ats.ats.service.matching.MatchingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

@Controller
public class ResumeController {

    @Autowired
    private TikaService tika;

    @Autowired
    private AiService ai;

    @Autowired
    private DriveService drive;

    @Autowired
    private MatchingService matchingService;

    @Autowired
    private LlmClient llmClient;

    @Autowired
    private AtsScoreRepository repo;

    @GetMapping("/resume/upload")
    public String uploadPage() {
        return "upload-resume";
    }

    @PostMapping("/resume/upload")
    public String upload(@RequestParam MultipartFile file,
                         @RequestParam String jobDesc,
                         @RequestParam(required = false) Long jobId,
                         Principal principal,
                         Model model) throws Exception {

        try {
            // Check if user is authenticated
            if (principal == null) {
                model.addAttribute("error", "Please login to upload resumes");
                return "upload-resume";
            }
            
            // 1. Extract text using TikaService
            String text = tika.extractText(file);

            // 2. Extract skills using AiService
            String skillsPrompt = "Extract the technical skills from this resume as a comma-separated list: " + text;
            String skillsText = llmClient.ask(skillsPrompt);

            // 3. Compute semantic score using MatchingService
            double semanticScore = matchingService.computeSemanticScore(text, jobDesc);

            // 4. Generate explanation using AiService/LLM
            String explanationPrompt = String.format(
                "Analyze this resume against the job description and provide a detailed explanation of the match. " +
                "Resume: %s. Job Description: %s. Include strengths, weaknesses, and missing skills.",
                text.substring(0, Math.min(text.length(), 2000)), jobDesc.substring(0, Math.min(jobDesc.length(), 1000))
            );
            String explanation = llmClient.ask(explanationPrompt);

            // 5. Upload file to Drive
            String link = drive.uploadFile(file);

            // 6. Save AtsScore
            AtsScore atsScore = new AtsScore();
            atsScore.setCandidateName(principal.getName());
            atsScore.setJobId(jobId);
            atsScore.setSemanticScore(semanticScore);
            atsScore.setExplanation(explanation);
            atsScore.setDriveLink(link);
            repo.save(atsScore);

            model.addAttribute("score", semanticScore);
            model.addAttribute("explanation", explanation);
            model.addAttribute("skills", skillsText);
            model.addAttribute("driveLink", link);
            model.addAttribute("candidateName", principal.getName());

            return "result";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error processing resume: " + e.getMessage());
            e.printStackTrace();
            return "upload-resume";
        }
    }
}
