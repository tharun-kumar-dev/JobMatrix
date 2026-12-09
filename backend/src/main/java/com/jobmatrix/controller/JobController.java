package com.jobmatrix.controller;

import com.jobmatrix.model.JobPosting;
import com.jobmatrix.service.CurrentUserService;
import com.jobmatrix.service.JobService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for job posting operations.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>Public read: list, search, get by id</li>
 *   <li>Employer-only write: create, update, delete</li>
 *   <li>Employer-only read: list jobs posted by a specific employer</li>
 * </ul>
 *
 * <p>Ownership is enforced per-request: an employer can only modify jobs
 * whose {@code employerId} matches their own user id. This is checked
 * inside the method body (not just via {@code @PreAuthorize}) so that
 * a 403 with a clear message is returned instead of a generic 404.
 */
@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;
    private final CurrentUserService currentUserService;

    public JobController(JobService jobService, CurrentUserService currentUserService) {
        this.jobService = jobService;
        this.currentUserService = currentUserService;
    }

    /**
     * List all ACTIVE jobs. Public endpoint - no authentication required.
     * Only ACTIVE jobs are returned so candidates don't see expired/closed listings.
     */
    @GetMapping
    public ResponseEntity<List<JobPosting>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllActiveJobs());
    }

    /**
     * Get all jobs posted by a specific employer, including their application counts.
     * Unlike getAllJobs() (which returns only ACTIVE jobs for candidates), this returns
     * every job the employer posted regardless of status, so recruiters can see and manage
     * all of their listings.
     */
    @GetMapping("/employer/{employerId}")
    public ResponseEntity<List<JobPosting>> getJobsByEmployer(@PathVariable Long employerId) {
        return ResponseEntity.ok(jobService.getJobsByEmployer(employerId));
    }

    /**
     * Search jobs with optional filters. All filters are optional - null values
     * are treated as "no filter". Only ACTIVE jobs are returned.
     */
    @GetMapping("/search")
    public ResponseEntity<List<JobPosting>> searchJobs(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) Double minSalary) {
        return ResponseEntity.ok(jobService.searchJobs(title, location, jobType, minSalary));
    }

    /**
     * Get a single job by id. Public endpoint.
     */
    @GetMapping("/{id}")
    public ResponseEntity<JobPosting> getJobById(@PathVariable Long id) {
        return jobService.getJobById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Create a new job posting. Only employers may post jobs.
     * The employerId is taken from the authenticated user's JWT, never from the
     * request body, so a candidate cannot forge a job on behalf of another employer.
     */
    @PostMapping
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<?> createJob(@RequestBody JobPosting jobPosting) {
        Long employerId = currentUserService.getCurrentUserId();
        if (employerId == null) {
            return ResponseEntity.status(401).body("Unable to determine authenticated user");
        }
        JobPosting job = jobService.createJob(jobPosting, employerId);
        return ResponseEntity.ok(job);
    }

    /**
     * Update an existing job. Only the employer who posted the job may edit it.
     * Returns 403 if the current user is not the job owner.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<?> updateJob(@PathVariable Long id, @RequestBody JobPosting jobPostingDetails) {
        Long employerId = currentUserService.getCurrentUserId();
        try {
            return jobService.updateJob(id, jobPostingDetails, employerId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        }
    }

    /**
     * Delete a job. Only the employer who posted the job may delete it.
     * Returns 403 if the current user is not the job owner.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<?> deleteJob(@PathVariable Long id) {
        Long employerId = currentUserService.getCurrentUserId();
        try {
            boolean deleted = jobService.deleteJob(id, employerId);
            if (deleted) {
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        }
    }
}