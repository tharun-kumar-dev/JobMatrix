package com.jobmatrix.service;

import com.jobmatrix.dto.ApplicationWithCandidateDTO;
import com.jobmatrix.model.CandidateProfile;
import com.jobmatrix.model.JobApplication;
import com.jobmatrix.model.JobPosting;
import com.jobmatrix.model.User;
import com.jobmatrix.repository.CandidateProfileRepository;
import com.jobmatrix.repository.JobApplicationRepository;
import com.jobmatrix.repository.JobPostingRepository;
import com.jobmatrix.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for job application operations.
 *
 * <p>This service encapsulates business logic related to:
 * <ul>
 *   <li>Applying for jobs</li>
 *   <li>Managing application status</li>
 *   <li>Retrieving applications for candidates and employers</li>
 * </ul>
 */
@Service
public class ApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobPostingRepository jobPostingRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final UserRepository userRepository;
    private final MatchingService matchingService;
    private final NotificationService notificationService;

    public ApplicationService(JobApplicationRepository applicationRepository,
                              JobPostingRepository jobPostingRepository,
                              CandidateProfileRepository candidateProfileRepository,
                              UserRepository userRepository,
                              MatchingService matchingService,
                              NotificationService notificationService) {
        this.applicationRepository = applicationRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.candidateProfileRepository = candidateProfileRepository;
        this.userRepository = userRepository;
        this.matchingService = matchingService;
        this.notificationService = notificationService;
    }

    /**
     * Apply for a job.
     */
    @Transactional
    public JobApplication applyToJob(Long jobId, Long candidateId) {
        // Verify job exists and is active
        JobPosting job = jobPostingRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!"ACTIVE".equals(job.getStatus())) {
            throw new RuntimeException("This job is no longer accepting applications. Job status: " + job.getStatus());
        }

        // Verify candidate profile exists
        CandidateProfile candidate = candidateProfileRepository.findByUserId(candidateId)
                .orElseThrow(() -> new RuntimeException("Candidate profile not found"));

        // Check for duplicate application
        if (applicationRepository.findByJobIdAndCandidateId(jobId, candidateId).isPresent()) {
            throw new RuntimeException("You have already applied for this job");
        }

        // Calculate match score
        double score = matchingService.calculateMatchScore(candidate.getSkills(), job.getSkillsRequired());

        // Create application
        JobApplication application = new JobApplication(jobId, candidateId);
        application.setMatchScore(score);
        JobApplication savedApplication = applicationRepository.save(application);

        // Update application count on job (within same transaction)
        job.setApplicationCount(job.getApplicationCount() + 1);
        jobPostingRepository.save(job);

        // Send notification (best effort, doesn't affect transaction)
        try {
            String candidateEmail = userRepository.findById(candidateId)
                    .map(User::getEmail)
                    .orElse("candidate@example.com");
            notificationService.sendEmailNotification(
                    candidateEmail,
                    "Application Submitted - " + job.getTitle(),
                    "Your application for " + job.getTitle() + " has been submitted with match score: " + score + "%"
            );
        } catch (Exception e) {
            // Log but don't fail the transaction
            System.err.println("Failed to send notification: " + e.getMessage());
        }

        return savedApplication;
    }

    /**
     * Legacy alias for applyToJob.
     * @deprecated Use {@link #applyToJob(Long, Long)}
     */
    @Transactional
    public Object applyForJob(Long jobId, Long candidateId) {
        return applyToJob(jobId, candidateId);
    }

    /**
     * Get all applications for a candidate.
     */
    @Transactional(readOnly = true)
    public List<JobApplication> getCandidateApplications(Long candidateId) {
        return applicationRepository.findByCandidateId(candidateId);
    }

    /**
     * Get all applications for a job.
     */
    @Transactional(readOnly = true)
    public List<JobApplication> getJobApplications(Long jobId) {
        return applicationRepository.findByJobId(jobId);
    }

    /**
     * Update application status.
     */
    @Transactional
    public JobApplication updateApplicationStatus(Long id, String status, Long employerId) {
        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        // Verify employer owns the job
        JobPosting job = jobPostingRepository.findById(application.getJobId())
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!employerId.equals(job.getEmployerId())) {
            throw new RuntimeException("You can only manage applications for jobs you posted");
        }

        application.setStatus(status);
        JobApplication saved = applicationRepository.save(application);

        // Send notification to candidate
        try {
            String candidateEmail = userRepository.findById(application.getCandidateId())
                    .map(User::getEmail)
                    .orElse("candidate@example.com");
            notificationService.sendEmailNotification(
                    candidateEmail,
                    "Application Status Updated",
                    "Your application status has been updated to: " + status
            );
        } catch (Exception e) {
            System.err.println("Failed to send notification: " + e.getMessage());
        }

        return saved;
    }

    /**
     * Legacy alias for updateApplicationStatus.
     * @deprecated Use {@link #updateApplicationStatus(Long, String, Long)}
     */
    @Transactional
    public Object updateStatus(Long id, String status, Long employerId) {
        return updateApplicationStatus(id, status, employerId);
    }

    /**
     * Get applications with full candidate details for an employer.
     */
    @Transactional(readOnly = true)
    public List<ApplicationWithCandidateDTO> getJobApplicationsWithCandidates(Long jobId) {
        List<JobApplication> applications = applicationRepository.findByJobId(jobId);

        return applications.stream()
                .map(app -> mapToDTO(app))
                .collect(Collectors.toList());
    }

    private ApplicationWithCandidateDTO mapToDTO(JobApplication app) {
        ApplicationWithCandidateDTO dto = new ApplicationWithCandidateDTO();
        dto.setId(app.getId());
        dto.setJobId(app.getJobId());
        dto.setCandidateId(app.getCandidateId());
        dto.setStatus(app.getStatus());
        dto.setMatchScore(app.getMatchScore());
        dto.setAppliedAt(app.getAppliedAt());
        dto.setCoverLetter(app.getCoverLetter());

        // Fetch candidate user info
        userRepository.findById(app.getCandidateId()).ifPresent(user -> {
            dto.setCandidateEmail(user.getEmail());
        });

        // Fetch candidate profile
        candidateProfileRepository.findByUserId(app.getCandidateId()).ifPresent(profile -> {
            dto.setCandidateName(profile.getFullName());
            dto.setCandidateTitle(profile.getTitle());
            dto.setCandidatePhone(profile.getPhone());
            dto.setCandidateSkills(profile.getSkills());
            dto.setCandidateYearsExperience(profile.getYearsExperience());
            dto.setResumePath(profile.getResumePath());
        });

        return dto;
    }

    // Alias for backward compatibility
    @Transactional(readOnly = true)
    public List<ApplicationWithCandidateDTO> getApplicationsWithCandidates(Long jobId) {
        return getJobApplicationsWithCandidates(jobId);
    }

    /**
     * Get total number of applications.
     */
    @Transactional(readOnly = true)
    public long getTotalApplications() {
        return applicationRepository.count();
    }

    /**
     * Count applications by status.
     */
    @Transactional(readOnly = true)
    public long countPendingApplications() {
        return applicationRepository.countByStatus("APPLIED");
    }

    /**
     * Get average match score across all applications.
     */
    @Transactional(readOnly = true)
    public double getAverageMatchScore() {
        return applicationRepository.findAll().stream()
                .filter(a -> a.getMatchScore() != null)
                .mapToDouble(JobApplication::getMatchScore)
                .average()
                .orElse(0.0);
    }

    /**
     * Delete an application (admin only).
     */
    @Transactional
    public void deleteApplicationById(Long id) {
        applicationRepository.deleteById(id);
    }

    /**
     * Get all applications as maps for admin panel (enriches with job and candidate details).
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllApplicationsAsMaps() {
        List<JobApplication> apps = applicationRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (JobApplication app : apps) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("id", app.getId());
            entry.put("jobId", app.getJobId());
            entry.put("candidateId", app.getCandidateId());
            entry.put("coverLetter", app.getCoverLetter());
            entry.put("status", app.getStatus());
            entry.put("matchScore", app.getMatchScore());
            entry.put("appliedAt", app.getAppliedAt());

            // Enrich with job details
            jobPostingRepository.findById(app.getJobId()).ifPresent(job -> {
                Map<String, Object> jobMap = new HashMap<>();
                jobMap.put("id", job.getId());
                jobMap.put("title", job.getTitle());
                jobMap.put("location", job.getLocation());
                jobMap.put("salaryMin", job.getSalaryMin());
                jobMap.put("salaryMax", job.getSalaryMax());
                jobMap.put("jobType", job.getJobType());
                jobMap.put("status", job.getStatus());
                jobMap.put("description", job.getDescription());

                // Enrich with employer details
                userRepository.findById(job.getEmployerId()).ifPresent(emp -> {
                    Map<String, Object> empMap = new HashMap<>();
                    empMap.put("id", emp.getId());
                    empMap.put("username", emp.getUsername());
                    empMap.put("email", emp.getEmail());
                    jobMap.put("employer", empMap);
                });
                entry.put("job", jobMap);
            });

            // Enrich with candidate details
            userRepository.findById(app.getCandidateId()).ifPresent(cand -> {
                Map<String, Object> candMap = new HashMap<>();
                candMap.put("id", cand.getId());
                candMap.put("username", cand.getUsername());
                candMap.put("email", cand.getEmail());
                entry.put("candidate", candMap);
            });

            result.add(entry);
        }

        return result;
    }
}