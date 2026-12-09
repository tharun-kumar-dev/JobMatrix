package com.jobmatrix.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a candidate applying for a specific job.
 *
 * <p>This is a join/association table in the data model but is treated as a
 * first-class entity because it carries per-application data: status,
 * match score, cover letter, and timestamp. A pure many-to-many would lose
 * those fields.
 *
 * <p>Uniqueness of (jobId, candidateId) is enforced at the application layer
 * (the controller checks before insert) rather than via a DB constraint, so
 * the duplicate-application case returns a friendly 400 instead of a 500.
 */
@Entity
@Table(name = "job_applications", indexes = {
    @Index(name = "idx_job_application_job_id", columnList = "job_id"),
    @Index(name = "idx_job_application_candidate_id", columnList = "candidate_id"),
    @Index(name = "idx_job_application_status", columnList = "status")
})
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "cover_letter", columnDefinition = "TEXT")
    private String coverLetter;

    @Column(name = "status")
    private String status = "APPLIED";

    @Column(name = "match_score")
    private Double matchScore;

    @Column(name = "applied_at")
    private LocalDateTime appliedAt = LocalDateTime.now();

    public JobApplication() {
    }

    public JobApplication(Long jobId, Long candidateId) {
        this.jobId = jobId;
        this.candidateId = candidateId;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
    }

    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }

    public Double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(Double matchScore) {
        this.matchScore = matchScore;
    }
}