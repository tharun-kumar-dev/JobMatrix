package com.jobmatrix.model;

import jakarta.persistence.*;

/**
 * Extended profile for an employer user.
 *
 * <p>Mirrors {@link CandidateProfile}: a separate table from {@code users}
 * so that only employer users carry company metadata, and the profile can
 * be created lazily at registration without coupling it to the user row.
 * The unique index on {@code user_id} ensures one profile per employer.
 */
@Entity
@Table(name = "employer_profiles", indexes = {
    @Index(name = "idx_employer_profile_user_id", columnList = "user_id", unique = true)
})
public class EmployerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "company_name", length = 100)
    private String companyName;

    @Column(length = 100)
    private String website;

    @Column(length = 100)
    private String industry;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String location;

    public EmployerProfile() {
    }

    public EmployerProfile(Long userId) {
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

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}