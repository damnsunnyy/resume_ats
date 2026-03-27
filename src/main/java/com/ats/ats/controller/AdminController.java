package com.ats.ats.controller;

import com.ats.ats.repository.AtsScoreRepository;
import com.ats.ats.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AtsScoreRepository atsScoreRepository;

    @Autowired
    private JobRepository jobRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List atsScores = atsScoreRepository.findAll();
        model.addAttribute("scores", atsScores);
        
        // Add statistics
        model.addAttribute("jobCount", jobRepository.count());
        
        // Calculate average score
        double avgScore = atsScores.stream()
            .mapToDouble(score -> ((com.ats.ats.entity.AtsScore) score).getSemanticScore())
            .average()
            .orElse(0.0);
        model.addAttribute("avgScore", avgScore);
        
        return "admin-dashboard";
    }
    
    @GetMapping("/delete/{id}")
    public String deleteScore(@PathVariable Long id) {
        atsScoreRepository.deleteById(id);
        return "redirect:/admin/dashboard";
    }
}
