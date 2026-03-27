package com.ats.ats.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ats_score")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AtsScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String candidateName;
    
    @Column(name = "job_id")
    private Long jobId;
    
    private String driveLink;
    
    private double semanticScore;
    
    @Column(length = 5000)
    private String explanation;
}
