package com.jobmatrix.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for admin-only operations.
 *
 * <p>This service encapsulates business logic for:
 * <ul>
 *   <li>Platform analytics and statistics</li>
 *   <li>User management (delete users)</li>
 *   <li>Job management (delete jobs)</li>
 *   <li>Application management (view all, delete)</li>
 * </ul>
 */
@Service
public class AdminService {

    private final UserService userService;
    private final JobService jobService;
    private final ApplicationService applicationService;

    public AdminService(UserService userService,
                        JobService jobService,
                        ApplicationService applicationService) {
        this.userService = userService;
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    /**
     * Get platform analytics.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAnalytics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userService.getTotalUsers());
        stats.put("totalJobs", jobService.getTotalJobs());
        stats.put("totalApplications", applicationService.getTotalApplications());
        stats.put("activeJobs", jobService.countActiveJobs());
        stats.put("pendingApplications", applicationService.countPendingApplications());

        // Calculate average match score
        double avgScore = applicationService.getAverageMatchScore();
        stats.put("averageMatchScore", Math.round(avgScore * 10.0) / 10.0);

        return stats;
    }

    /**
     * Delete a user (admin only).
     */
    @Transactional
    public boolean deleteUser(Long userId) {
        return userService.deleteUser(userId);
    }

    /**
     * Delete a job (admin only).
     */
    @Transactional
    public boolean deleteJob(Long jobId) {
        return jobService.deleteJobById(jobId);
    }

    /**
     * Delete an application (admin only).
     */
    @Transactional
    public boolean deleteApplication(Long id) {
        applicationService.deleteApplicationById(id);
        return true;
    }
}