

package com.ats.ats.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ats.ats.model.Candidate;
import com.ats.ats.service.CandidateService;

@RestController
@RequestMapping("/candidates")
public class CandidateController {

    private final CandidateService service;

    public CandidateController(CandidateService service) {
        this.service = service;
    }

    @PostMapping
    public Candidate addCandidate(@RequestBody Candidate candidate) {
        return service.saveCandidate(candidate);
    }

    @GetMapping
    public List<Candidate> getAll() {
        return service.getAllCandidates();
    }
}

