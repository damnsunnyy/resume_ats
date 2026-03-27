package com.ats.ats.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ats.ats.model.Job;

public interface JobRepository extends JpaRepository<Job, Long> {
}
