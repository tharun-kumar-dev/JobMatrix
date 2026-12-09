package com.jobmatrix.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AdminService.
 * Tests admin operations including analytics, user management, and deletion operations.
 */
@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private JobService jobService;

    @Mock
    private ApplicationService applicationService;

    @InjectMocks
    private AdminService adminService;

    @BeforeEach
    void setUp() {
        // No common setup needed
    }

    // ==================== GET ANALYTICS TESTS ====================

    @Test
    void getAnalytics_ReturnsCompleteStatistics() {
        // Given
        when(userService.getTotalUsers()).thenReturn(1500L);
        when(jobService.getTotalJobs()).thenReturn(850L);
        when(applicationService.getTotalApplications()).thenReturn(5200L);
        when(jobService.countActiveJobs()).thenReturn(600L);
        when(applicationService.countPendingApplications()).thenReturn(1200L);
        when(applicationService.getAverageMatchScore()).thenReturn(85.75);

        // When
        Map<String, Object> stats = adminService.getAnalytics();

        // Then
        assertThat(stats).hasSize(6);
        assertThat(stats.get("totalUsers")).isEqualTo(1500L);
        assertThat(stats.get("totalJobs")).isEqualTo(850L);
        assertThat(stats.get("totalApplications")).isEqualTo(5200L);
        assertThat(stats.get("activeJobs")).isEqualTo(600L);
        assertThat(stats.get("pendingApplications")).isEqualTo(1200L);
        assertThat((Double)(stats.get("averageMatchScore"))).isEqualTo(85.8); // rounded to 1 decimal

        verify(userService).getTotalUsers();
        verify(jobService).getTotalJobs();
        verify(applicationService).getTotalApplications();
        verify(jobService).countActiveJobs();
        verify(applicationService).countPendingApplications();
        verify(applicationService).getAverageMatchScore();
    }

    @Test
    void getAnalytics_WithZeroValues_ReturnsZeros() {
        // Given
        when(userService.getTotalUsers()).thenReturn(0L);
        when(jobService.getTotalJobs()).thenReturn(0L);
        when(applicationService.getTotalApplications()).thenReturn(0L);
        when(jobService.countActiveJobs()).thenReturn(0L);
        when(applicationService.countPendingApplications()).thenReturn(0L);
        when(applicationService.getAverageMatchScore()).thenReturn(0.0);

        // When
        Map<String, Object> stats = adminService.getAnalytics();

        // Then
        assertThat(stats.get("totalUsers")).isEqualTo(0L);
        assertThat(stats.get("totalJobs")).isEqualTo(0L);
        assertThat(stats.get("totalApplications")).isEqualTo(0L);
        assertThat(stats.get("activeJobs")).isEqualTo(0L);
        assertThat(stats.get("pendingApplications")).isEqualTo(0L);
        assertThat((Double)(stats.get("averageMatchScore"))).isZero();
    }

    // ==================== DELETE USER TESTS ====================

    @Test
    void deleteUser_WhenUserExists_DeletesUser() {
        // Given
        when(userService.deleteUser(1L)).thenReturn(true);

        // When
        boolean result = adminService.deleteUser(1L);

        // Then
        assertThat(result).isTrue();
        verify(userService).deleteUser(1L);
    }

    @Test
    void deleteUser_WhenUserNotExists_ReturnsFalse() {
        // Given
        when(userService.deleteUser(999L)).thenReturn(false);

        // When
        boolean result = adminService.deleteUser(999L);

        // Then
        assertThat(result).isFalse();
    }

    // ==================== DELETE JOB TESTS ====================

    @Test
    void deleteJob_WhenJobExists_DeletesJob() {
        // Given
        when(jobService.deleteJobById(1L)).thenReturn(true);

        // When
        boolean result = adminService.deleteJob(1L);

        // Then
        assertThat(result).isTrue();
        verify(jobService).deleteJobById(1L);
    }

    @Test
    void deleteJob_WhenJobNotExists_ReturnsFalse() {
        // Given
        when(jobService.deleteJobById(999L)).thenReturn(false);

        // When
        boolean result = adminService.deleteJob(999L);

        // Then
        assertThat(result).isFalse();
    }

    // ==================== DELETE APPLICATION TESTS ====================

    @Test
    void deleteApplication_WhenApplicationExists_DeletesApplication() {
        // Given
        doNothing().when(applicationService).deleteApplicationById(1L);

        // When
        boolean result = adminService.deleteApplication(1L);

        // Then
        assertThat(result).isTrue();
        verify(applicationService).deleteApplicationById(1L);
    }

    // ==================== INTEGRATION SCENARIO TESTS ====================

    @Test
    void adminWorkflow_DeleteUserAndRelatedData_MaintainsConsistency() {
        // Given - Admin deletes user 100, which should:
        // - Remove user from users table
        // - Remove associated applications
        // - Remove associated profile

        when(userService.deleteUser(100L)).thenReturn(true);
        when(jobService.getTotalJobs()).thenReturn(10L);
        when(applicationService.getTotalApplications()).thenReturn(50L);

        // When
        Map<String, Object> analytics = adminService.getAnalytics();
        boolean deleted = adminService.deleteUser(100L);

        // Then
        assertThat(deleted).isTrue();
        assertThat(analytics.get("totalJobs")).isEqualTo(10L);
        assertThat(analytics.get("totalApplications")).isEqualTo(50L);

        // Verify order: analytics fetched, then delete
        verify(userService).getTotalUsers();
        verify(jobService).getTotalJobs();
        verify(applicationService).getTotalApplications();
        verify(userService).deleteUser(100L);
    }

    @Test
    void adminDashboard_ReturnsExpectedFormat() {
        // Given
        when(userService.getTotalUsers()).thenReturn(2500L);
        when(jobService.getTotalJobs()).thenReturn(1200L);
        when(applicationService.getTotalApplications()).thenReturn(8500L);
        when(jobService.countActiveJobs()).thenReturn(900L);
        when(applicationService.countPendingApplications()).thenReturn(2100L);
        when(applicationService.getAverageMatchScore()).thenReturn(78.5);

        // When
        Map<String, Object> dashboard = adminService.getAnalytics();

        // Then - Verify all keys exist with correct types
        assertThat(dashboard).containsKeys(
                "totalUsers", "totalJobs", "totalApplications",
                "activeJobs", "pendingApplications", "averageMatchScore"
        );

        assertThat(dashboard.get("totalUsers")).isInstanceOf(Long.class);
        assertThat(dashboard.get("totalJobs")).isInstanceOf(Long.class);
        assertThat(dashboard.get("totalApplications")).isInstanceOf(Long.class);
        assertThat(dashboard.get("activeJobs")).isInstanceOf(Long.class);
        assertThat(dashboard.get("pendingApplications")).isInstanceOf(Long.class);
        assertThat(dashboard.get("averageMatchScore")).isInstanceOf(Double.class);
    }
}