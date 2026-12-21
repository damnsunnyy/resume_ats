package com.ats.ats.controller;

import com.ats.ats.entity.AtsScore;
import com.ats.ats.repository.AtsScoreRepository;
import com.ats.ats.service.*;
import com.ats.ats.service.ai.LlmClient;
import com.ats.ats.service.matching.MatchingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

@Controller
public class ResumeController {

    private static final Logger log = LoggerFactory.getLogger(ResumeController.class);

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
    public String upload(@RequestParam(required = false) MultipartFile file,
                         @RequestParam(required = false) String jobDesc,
                         @RequestParam(required = false) Long jobId,
                         Principal principal,
                         Model model) throws Exception {

        try {
            // Check if user is authenticated
            if (principal == null) {
                return showUploadError(model, "Please log in to upload a resume.", jobDesc);
            }

            if (file == null || file.isEmpty()) {
                return showUploadError(model, "Choose a resume file before submitting.", jobDesc);
            }

            if (jobDesc == null || jobDesc.isBlank()) {
                return showUploadError(model, "Paste the job description before submitting.", jobDesc);
            }
            jobDesc = jobDesc.trim();
            if (jobDesc.length() > 10_000) {
                return showUploadError(model, "Job descriptions must be 10,000 characters or fewer.", jobDesc.substring(0, 10_000));
            }
            
            // 1. Extract text using TikaService
            String text = tika.extractText(file);
            if (text == null || text.isBlank()) {
                return showUploadError(model, "We couldn't find readable text in that file. Try another PDF or Word document.", jobDesc);
            }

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
            log.error("Resume processing failed", e);
            return showUploadError(model, "We couldn't process that resume. Check the file and try again.", jobDesc);
        }
    }

    private String showUploadError(Model model, String message, String jobDesc) {
        model.addAttribute("error", message);
        if (jobDesc != null) {
            model.addAttribute("jobDesc", jobDesc);
        }
        return "upload-resume";
    }
}
