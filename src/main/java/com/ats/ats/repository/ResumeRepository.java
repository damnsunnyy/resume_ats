package com.ats.ats.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ats.ats.model.Resume;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {
}
