package com.ats.ats.controller;

import com.ats.ats.entity.AtsScore;
import com.ats.ats.model.Job;
import com.ats.ats.repository.AtsScoreRepository;
import com.ats.ats.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/jobs")
public class JobWebController {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private AtsScoreRepository atsScoreRepository;

    // List all jobs
    @GetMapping
    public String listJobs(Model model) {
        List<Job> jobs = jobRepository.findAll();
        model.addAttribute("jobs", jobs);
        return "jobs";
    }

    // Show job creation form
    @GetMapping("/new")
    public String showJobForm(Model model) {
        model.addAttribute("job", new Job());
        return "job-form";
    }

    // Save job
    @PostMapping("/save")
    public String saveJob(@ModelAttribute Job job) {
        jobRepository.save(job);
        return "redirect:/jobs";
    }

    // View job details
    @GetMapping("/{id}")
    public String viewJob(@PathVariable Long id, Model model) {
        return jobRepository.findById(id)
                .map(job -> {
                    model.addAttribute("job", job);
                    return "job-detail";
                })
                .orElse("redirect:/jobs");
    }

    // View ranked candidates for a job
    @GetMapping("/{id}/ranked")
    public String rankedCandidates(@PathVariable Long id, Model model) {
        return jobRepository.findById(id)
                .map(job -> {
                    List<AtsScore> candidates = atsScoreRepository.findByJobIdOrderBySemanticScoreDesc(id);
                    model.addAttribute("candidates", candidates);
                    model.addAttribute("jobTitle", job.getJobTitle());
                    return "ranked-candidates";
                })
                .orElse("redirect:/jobs");
    }
}

