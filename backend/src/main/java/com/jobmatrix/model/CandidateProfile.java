package com.jobmatrix.model;

import jakarta.persistence.*;

/**
 * Extended profile for a candidate user.
 *
 * <p>This is a separate table from {@code users} rather than a single
 * joined entity because:
 * <ul>
 *   <li>Not every user is a candidate (employers/admins have no profile here).</li>
 *   <li>Profile fields are optional and can be updated independently of
 *       auth credentials.</li>
 *   <li>A one-to-one relationship would couple the user lifecycle to the
 *       profile lifecycle; keeping them separate lets a profile be created
 *       lazily (on registration) and deleted without touching the user row.</li>
 * </ul>
 *
 * <p>Skills are stored as a comma-separated string (e.g. "Java, Spring, SQL")
 * rather than a normalized set. This keeps the matching algorithm simple and
 * avoids an extra join table for a feature that is keyword-matching only.
 */
@Entity
@Table(name = "candidate_profiles", indexes = {
    @Index(name = "idx_candidate_profile_user_id", columnList = "user_id", unique = true)
})
public class CandidateProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(name = "title", length = 100)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(length = 20)
    private String phone;

    @Column(columnDefinition = "TEXT")
    private String skills;

    @Column(name = "years_experience")
    private Integer yearsExperience;

    @Column(name = "resume_path", length = 255)
    private String resumePath;

    public CandidateProfile() {
    }

    public CandidateProfile(Long userId) {
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public Integer getYearsExperience() {
        return yearsExperience;
    }

    public void setYearsExperience(Integer yearsExperience) {
        this.yearsExperience = yearsExperience;
    }

    public String getResumePath() {
        return resumePath;
    }

    public void setResumePath(String resumePath) {
        this.resumePath = resumePath;
    }
}