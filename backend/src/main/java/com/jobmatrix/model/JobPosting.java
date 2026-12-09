package com.jobmatrix.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * A job listing posted by an employer.
 *
 * <p>Design notes:
 * <ul>
 *   <li>The owner is stored as {@code employerId} (a FK to the users table)
 *       rather than a JPA relationship, so queries for "jobs by employer"
 *       stay simple and avoid join-fetching the user on every read.</li>
 *   <li>{@code applicationCount} is a denormalized counter incremented on each
 *       application. It trades a tiny write cost for a much cheaper dashboard
 *       query (no COUNT over the applications table).</li>
 *   <li>{@code averageRating} is likewise denormalized - it is recomputed
 *       whenever a job rating is added or updated.</li>
 *   <li>Status defaults to ACTIVE so new jobs are visible to candidates
 *       immediately. Employers can set it to INACTIVE/CLOSED to hide a job.</li>
 * </ul>
 */
@Entity
@Table(name = "job_postings", indexes = {
    @Index(name = "idx_job_posting_employer_id", columnList = "employer_id"),
    @Index(name = "idx_job_posting_status", columnList = "status"),
    @Index(name = "idx_job_posting_created_at", columnList = "created_at")
})
public class JobPosting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employer_id", nullable = false)
    private Long employerId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    @Column(name = "skills_required", columnDefinition = "TEXT")
    private String skillsRequired;

    @Column(name = "salary_min")
    private Double salaryMin;

    @Column(name = "salary_max")
    private Double salaryMax;

    @Column(length = 100)
    private String location;

    @Column(name = "job_type", length = 20)
    private String jobType;

    @Column(length = 20)
    private String status = "ACTIVE";

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "application_count")
    private Integer applicationCount = 0;

    @Column(name = "average_rating")
    private Double averageRating = 0.0;

    public JobPosting() {
    }

    public JobPosting(Long employerId, String title) {
        this.employerId = employerId;
        this.title = title;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmployerId() {
        return employerId;
    }

    public void setEmployerId(Long employerId) {
        this.employerId = employerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRequirements() {
        return requirements;
    }

    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }

    public String getSkillsRequired() {
        return skillsRequired;
    }

    public void setSkillsRequired(String skillsRequired) {
        this.skillsRequired = skillsRequired;
    }

    public Double getSalaryMin() {
        return salaryMin;
    }

    public void setSalaryMin(Double salaryMin) {
        this.salaryMin = salaryMin;
    }

    public Double getSalaryMax() {
        return salaryMax;
    }

    public void setSalaryMax(Double salaryMax) {
        this.salaryMax = salaryMax;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getApplicationCount() {
        return applicationCount;
    }

    public void setApplicationCount(Integer applicationCount) {
        this.applicationCount = applicationCount;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }
}