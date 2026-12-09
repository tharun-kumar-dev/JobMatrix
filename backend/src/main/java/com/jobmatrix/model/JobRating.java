package com.jobmatrix.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * A rating and optional comment left by a user for a job.
 *
 * <p>One row per (job, user) pair. The controller enforces this uniqueness
 * at the application layer so a duplicate rating returns a friendly error
 * rather than a DB constraint violation. The job's {@code averageRating}
 * is recomputed whenever a rating is saved or updated.
 */
@Entity
@Table(name = "job_ratings", indexes = {
    @Index(name = "idx_job_rating_job_id", columnList = "job_id"),
    @Index(name = "idx_job_rating_user_id", columnList = "user_id")
})
public class JobRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public JobRating() {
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}