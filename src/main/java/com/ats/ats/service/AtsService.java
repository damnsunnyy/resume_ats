package com.ats.ats.service;

import com.ats.ats.entity.AtsScore;
import com.ats.ats.model.Skill;
import com.ats.ats.repository.AtsScoreRepository;
import com.ats.ats.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AtsService {

    private final AtsScoreRepository atsScoreRepository;
    private final SkillRepository skillRepository;

    public AtsService(AtsScoreRepository atsScoreRepository, SkillRepository skillRepository) {
        this.atsScoreRepository = atsScoreRepository;
        this.skillRepository = skillRepository;
    }

    /**
     * Legacy method for backward compatibility
     */
    public double calculateScore(List<String> resumeSkills, List<String> jobSkills) {
        int matchCount = 0;
        for (String skill : jobSkills) {
            if (resumeSkills.contains(skill.toLowerCase())) {
                matchCount++;
            }
        }
        return ((double) matchCount / jobSkills.size()) * 100;
    }

    /**
     * Save ATS score with skill mapping
     * @param candidateName Name of the candidate
     * @param jobId Job ID
     * @param semanticScore Semantic similarity score (0-100)
     * @param explanation AI-generated explanation
     * @param skills List of skills extracted from resume
     * @param driveLink Link to uploaded resume in Drive
     * @return Saved AtsScore entity
     */
    public AtsScore save(String candidateName, Long jobId, double semanticScore, 
                        String explanation, List<String> skills, String driveLink) {
        
        // Create and save AtsScore
        AtsScore atsScore = AtsScore.builder()
                .candidateName(candidateName)
                .jobId(jobId)
                .semanticScore(semanticScore)
                .explanation(explanation)
                .driveLink(driveLink)
                .build();
        
        AtsScore savedScore = atsScoreRepository.save(atsScore);
        
        // Map skills to Skill table (create if not exists)
        for (String skillName : skills) {
            String normalizedSkill = skillName.trim();
            if (!normalizedSkill.isEmpty()) {
                Skill skill = skillRepository.findByName(normalizedSkill)
                        .orElseGet(() -> {
                            // Create new skill if not exists
                            Skill newSkill = Skill.builder()
                                    .name(normalizedSkill)
                                    .build();
                            return skillRepository.save(newSkill);
                        });
            }
        }
        
        return savedScore;
    }

    /**
     * Get ranked candidates for a job sorted by semantic score (descending)
     * @param jobId Job ID
     * @return List of AtsScore sorted by semanticScore descending
     */
    public List<AtsScore> getRankedCandidates(Long jobId) {
        return atsScoreRepository.findByJobIdOrderBySemanticScoreDesc(jobId);
    }

    /**
     * Get all scores for a job
     * @param jobId Job ID
     * @return List of all AtsScore for the job
     */
    public List<AtsScore> getScoresByJob(Long jobId) {
        return atsScoreRepository.findByJobId(jobId);
    }
}
