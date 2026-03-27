package com.ats.ats.controller;

import com.ats.ats.entity.AtsScore;
import com.ats.ats.model.Job;
import com.ats.ats.repository.JobRepository;
import com.ats.ats.service.AtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private AtsService atsService;

    @GetMapping("/{jobId}/ranked")
    public ResponseEntity<List<AtsScore>> getRankedCandidates(@PathVariable Long jobId) {
        List<AtsScore> rankedCandidates = atsService.getRankedCandidates(jobId);
        return ResponseEntity.ok(rankedCandidates);
    }

    @GetMapping
    public ResponseEntity<List<Job>> getAllJobs() {
        return ResponseEntity.ok(jobRepository.findAll());
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<Job> getJob(@PathVariable Long jobId) {
        return jobRepository.findById(jobId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Job> createJob(@RequestBody Job job) {
        return ResponseEntity.ok(jobRepository.save(job));
    }
}

