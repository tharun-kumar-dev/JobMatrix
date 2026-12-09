package com.jobmatrix.controller;

import com.jobmatrix.dto.ApplicationWithCandidateDTO;
import com.jobmatrix.model.JobApplication;
import com.jobmatrix.service.ApplicationService;
import com.jobmatrix.service.CurrentUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;
import java.util.Map;

/**
 * REST controller for job application operations.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>Candidate-only: apply for a job, list own applications</li>
 *   <li>Employer-only: list applications for a job, update application status</li>
 * </ul>
 *
 * <p>Security model: the candidate id is always derived from the authenticated
 * user's JWT, never from the request body. This prevents a candidate from
 * applying on behalf of another user or forging an application.
 *
 * <p>Application flow: when a candidate applies, a match score is computed
 * against the job's required skills and stored on the application. The
 * employer's application counter on the job is incremented, and the candidate
 * receives an email notification.
 */
@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "http://127.0.0.1:3000", "http://127.0.0.1:5173"}, allowCredentials = "true")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final CurrentUserService currentUserService;

    public ApplicationController(ApplicationService applicationService,
                                 CurrentUserService currentUserService) {
        this.applicationService = applicationService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<?> applyToJob(@RequestBody Map<String, Long> request) {
        Long jobId = request.get("jobId");

        if (jobId == null) {
            return ResponseEntity.badRequest().body("jobId is required");
        }

        Long candidateId = currentUserService.getCurrentUserId();
        if (candidateId == null) {
            return ResponseEntity.status(401).body("Unable to determine authenticated user");
        }

        try {
            JobApplication result = applicationService.applyToJob(jobId, candidateId);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/candidate/{candidateId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<List<JobApplication>> getCandidateApplications(@PathVariable Long candidateId) {
        // Users can only view their own applications
        Long currentUserId = currentUserService.getCurrentUserId();
        if (currentUserId == null || !currentUserId.equals(candidateId)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(applicationService.getCandidateApplications(candidateId));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<List<JobApplication>> getJobApplications(@PathVariable Long jobId) {
        return ResponseEntity.ok(applicationService.getJobApplications(jobId));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<?> updateApplicationStatus(@PathVariable Long id, @RequestParam String status) {
        Long employerId = currentUserService.getCurrentUserId();
        try {
            JobApplication result = applicationService.updateApplicationStatus(id, status, employerId);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Get all applications for a job with full candidate details
     * This allows employers to see applicant names, contact info, and resumes
     */
    @GetMapping("/job/{jobId}/candidates")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<List<ApplicationWithCandidateDTO>> getJobApplicationsWithCandidates(@PathVariable Long jobId) {
        return ResponseEntity.ok(applicationService.getApplicationsWithCandidates(jobId));
    }
}