package com.ats.ats.service;



import java.util.List;

import org.springframework.stereotype.Service;

import com.ats.ats.model.Candidate;
import com.ats.ats.repository.CandidateRepository;

@Service
public class CandidateService {

    private final CandidateRepository repository;

    public CandidateService(CandidateRepository repository) {
        this.repository = repository;
    }

    public Candidate saveCandidate(Candidate candidate) {
        return repository.save(candidate);
    }

    public List<Candidate> getAllCandidates() {
        return repository.findAll();
    }
}

