package com.jobmatrix.service;

import com.jobmatrix.model.JobPosting;
import com.jobmatrix.repository.JobPostingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for job posting operations.
 *
 * <p>This service encapsulates all business logic related to:
 * <ul>
 *   <li>Creating, updating, and deleting job postings</li>
 *   <li>Searching and filtering jobs</li>
 *   <li>Managing job status and visibility</li>
 * </ul>
 */
@Service
public class JobService {

    private final JobPostingRepository jobPostingRepository;

    public JobService(JobPostingRepository jobPostingRepository) {
        this.jobPostingRepository = jobPostingRepository;
    }

    /**
     * Get all active jobs for public display.
     */
    @Transactional(readOnly = true)
    public List<JobPosting> getAllActiveJobs() {
        return jobPostingRepository.findByStatus("ACTIVE");
    }

    /**
     * Get all jobs posted by a specific employer.
     *
     * @param employerId the employer's user id
     * @return list of jobs posted by the employer
     */
    @Transactional(readOnly = true)
    public List<JobPosting> getJobsByEmployer(Long employerId) {
        return jobPostingRepository.findByEmployerId(employerId);
    }

    /**
     * Search jobs with optional filters.
     *
     * @param title search by job title or keywords
     * @param location search by location
     * @param jobType filter by job type (FULL_TIME, PART_TIME, CONTRACT, REMOTE)
     * @param minSalary filter by minimum salary
     * @return list of matching jobs
     */
    @Transactional(readOnly = true)
    public List<JobPosting> searchJobs(String title, String location, String jobType, Double minSalary) {
        return jobPostingRepository.searchJobs(title, location, jobType, minSalary);
    }

    /**
     * Get a single job by id.
     */
    @Transactional(readOnly = true)
    public Optional<JobPosting> getJobById(Long id) {
        return jobPostingRepository.findById(id);
    }

    /**
     * Create a new job posting.
     *
     * @param jobPosting the job details
     * @param employerId the id of the employer creating the job
     * @return the saved job posting
     */
    @Transactional
    public JobPosting createJob(JobPosting jobPosting, Long employerId) {
        jobPosting.setEmployerId(employerId);
        jobPosting.setStatus("ACTIVE"); // Default status
        return jobPostingRepository.save(jobPosting);
    }

    /**
     * Update an existing job posting.
     *
     * @param jobId the id of the job to update
     * @param jobPosting the updated job details
     * @param employerId the id of the employer (must own the job)
     * @return the updated job, or null if not found or not authorized
     */
    @Transactional
    public Optional<JobPosting> updateJob(Long jobId, JobPosting jobPosting, Long employerId) {
        return jobPostingRepository.findById(jobId).map(job -> {
            if (!employerId.equals(job.getEmployerId())) {
                throw new RuntimeException("Access denied");
            }
            job.setTitle(jobPosting.getTitle());
            job.setDescription(jobPosting.getDescription());
            job.setRequirements(jobPosting.getRequirements());
            job.setSkillsRequired(jobPosting.getSkillsRequired());
            job.setSalaryMin(jobPosting.getSalaryMin());
            job.setSalaryMax(jobPosting.getSalaryMax());
            job.setLocation(jobPosting.getLocation());
            job.setJobType(jobPosting.getJobType());
            job.setStatus(jobPosting.getStatus());
            return jobPostingRepository.save(job);
        });
    }

    /**
     * Delete a job posting.
     *
     * @param jobId the id of the job to delete
     * @param employerId the id of the employer (must own the job)
     * @return true if deleted, false if not found or not authorized
     */
    @Transactional
    public boolean deleteJob(Long jobId, Long employerId) {
        return jobPostingRepository.findById(jobId).map(job -> {
            if (!employerId.equals(job.getEmployerId())) {
                throw new RuntimeException("Access denied");
            }
            jobPostingRepository.delete(job);
            return true;
        }).orElse(false);
    }

    /**
     * Check if a job exists.
     */
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return jobPostingRepository.existsById(id);
    }

    /**
     * Check if the employer owns a job.
     */
    @Transactional(readOnly = true)
    public boolean isOwner(Long jobId, Long employerId) {
        return jobPostingRepository.findById(jobId)
                .map(job -> employerId.equals(job.getEmployerId()))
                .orElse(false);
    }

    /**
     * Get all jobs (including inactive ones) for admin panel.
     */
    @Transactional(readOnly = true)
    public List<JobPosting> getAllJobs() {
        return jobPostingRepository.findAll();
    }

    /**
     * Get total number of jobs.
     */
    @Transactional(readOnly = true)
    public long getTotalJobs() {
        return jobPostingRepository.count();
    }

    /**
     * Count active jobs.
     */
    @Transactional(readOnly = true)
    public long countActiveJobs() {
        return jobPostingRepository.countByStatus("ACTIVE");
    }

    /**
     * Delete a job by id (admin operation).
     */
    @Transactional
    public boolean deleteJobById(Long jobId) {
        if (!jobPostingRepository.existsById(jobId)) {
            return false;
        }
        jobPostingRepository.deleteById(jobId);
        return true;
    }

    /**
     * Increment the application count for a job.
     */
    @Transactional
    public void incrementApplicationCount(Long jobId) {
        jobPostingRepository.findById(jobId).ifPresent(job -> {
            job.setApplicationCount(job.getApplicationCount() + 1);
            jobPostingRepository.save(job);
        });
    }

    /**
     * Update the average rating for a job.
     */
    @Transactional
    public void updateAverageRating(Long jobId, Double averageRating) {
        jobPostingRepository.findById(jobId).ifPresent(job -> {
            job.setAverageRating(averageRating);
            jobPostingRepository.save(job);
        });
    }
}