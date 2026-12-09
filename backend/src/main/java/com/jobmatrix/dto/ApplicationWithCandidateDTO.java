package com.jobmatrix.dto;

import java.time.LocalDateTime;

/**
 * DTO that combines a job application with the candidate's profile details.
 *
 * <p>Used by the employer-facing endpoint {@code GET /api/applications/job/{jobId}/candidates}
 * so recruiters see the applicant's name, contact info, skills, and resume
 * in a single response without extra API calls.
 */
public class ApplicationWithCandidateDTO {
    private Long id;
    private Long jobId;
    private Long candidateId;
    private String status;
    private Double matchScore;
    private LocalDateTime appliedAt;
    private String coverLetter;

    // Candidate profile info (populated from CandidateProfile and User)
    private String candidateName;
    private String candidateTitle;
    private String candidateEmail;
    private String candidatePhone;
    private String candidateSkills;
    private Integer candidateYearsExperience;
    private String resumePath;

    public ApplicationWithCandidateDTO() {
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(Double matchScore) {
        this.matchScore = matchScore;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }

    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getCandidateTitle() {
        return candidateTitle;
    }

    public void setCandidateTitle(String candidateTitle) {
        this.candidateTitle = candidateTitle;
    }

    public String getCandidateEmail() {
        return candidateEmail;
    }

    public void setCandidateEmail(String candidateEmail) {
        this.candidateEmail = candidateEmail;
    }

    public String getCandidatePhone() {
        return candidatePhone;
    }

    public void setCandidatePhone(String candidatePhone) {
        this.candidatePhone = candidatePhone;
    }

    public String getCandidateSkills() {
        return candidateSkills;
    }

    public void setCandidateSkills(String candidateSkills) {
        this.candidateSkills = candidateSkills;
    }

    public Integer getCandidateYearsExperience() {
        return candidateYearsExperience;
    }

    public void setCandidateYearsExperience(Integer candidateYearsExperience) {
        this.candidateYearsExperience = candidateYearsExperience;
    }

    public String getResumePath() {
        return resumePath;
    }

    public void setResumePath(String resumePath) {
        this.resumePath = resumePath;
    }
}