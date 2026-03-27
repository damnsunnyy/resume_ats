package com.ats.ats.repository;
import com.ats.ats.entity.AtsScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AtsScoreRepository extends JpaRepository<AtsScore, Long> {
    
    List<AtsScore> findByJobId(Long jobId);
    
    @Query("SELECT a FROM AtsScore a WHERE a.jobId = :jobId ORDER BY a.semanticScore DESC")
    List<AtsScore> findByJobIdOrderBySemanticScoreDesc(@Param("jobId") Long jobId);
}
