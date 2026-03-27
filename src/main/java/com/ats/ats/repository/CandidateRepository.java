package com.ats.ats.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ats.ats.model.Candidate;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
}
