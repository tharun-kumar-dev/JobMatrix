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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ApplicationService.
 * Tests job application CRUD operations and candidate/employer application queries.
 */
@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private JobApplicationRepository applicationRepository;

    @Mock
    private JobPostingRepository jobPostingRepository;

    @Mock
    private CandidateProfileRepository candidateProfileRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MatchingService matchingService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ApplicationService applicationService;

    private JobPosting testJob;
    private CandidateProfile testCandidate;
    private User testEmployer;
    private JobApplication testApplication;

    @BeforeEach
    void setUp() {
        testJob = new JobPosting();
        testJob.setId(1L);
        testJob.setEmployerId(10L);
        testJob.setTitle("Software Engineer");
        testJob.setStatus("ACTIVE");
        testJob.setApplicationCount(0);

        testCandidate = new CandidateProfile();
        testCandidate.setId(1L);
        testCandidate.setUserId(20L);
        testCandidate.setFullName("John Doe");

        testEmployer = new User();
        testEmployer.setId(10L);
        testEmployer.setUsername("employer1");

        testApplication = new JobApplication(1L, 20L);
        testApplication.setId(1L);
        testApplication.setStatus("APPLIED");
        testApplication.setMatchScore(85.5);
    }

    // ==================== APPLY TO JOB TESTS ====================

    @Test
    void applyToJob_WithValidData_CreatesApplication() {
        // Given
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));
        when(candidateProfileRepository.findByUserId(20L)).thenReturn(Optional.of(testCandidate));
        when(applicationRepository.findByJobIdAndCandidateId(1L, 20L)).thenReturn(Optional.empty());
        when(matchingService.calculateMatchScore(any(), any())).thenReturn(85.5);
        when(applicationRepository.save(any(JobApplication.class))).thenReturn(testApplication);
        when(userRepository.findById(20L)).thenReturn(Optional.of(new User()));
        // Configure upload dir for resume download test

        // When
        JobApplication result = applicationService.applyToJob(1L, 20L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getMatchScore()).isEqualTo(85.5);
        verify(jobPostingRepository).save(testJob);
        verify(applicationRepository).save(any(JobApplication.class));
    }

    @Test
    void applyToJob_WhenJobNotActive_ThrowsException() {
        // Given
        testJob.setStatus("EXPIRED");
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));

        // When / Then
        assertThatThrownBy(() -> applicationService.applyToJob(1L, 20L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("no longer accepting applications");

        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToJob_WhenJobNotFound_ThrowsException() {
        // Given
        when(jobPostingRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> applicationService.applyToJob(999L, 20L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Job not found");

        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToJob_WhenCandidateNotFound_ThrowsException() {
        // Given
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));
        when(candidateProfileRepository.findByUserId(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> applicationService.applyToJob(1L, 99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Candidate profile not found");

        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToJob_WhenAlreadyApplied_ThrowsException() {
        // Given
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));
        when(candidateProfileRepository.findByUserId(20L)).thenReturn(Optional.of(testCandidate));
        when(applicationRepository.findByJobIdAndCandidateId(1L, 20L)).thenReturn(Optional.of(testApplication));

        // When / Then
        assertThatThrownBy(() -> applicationService.applyToJob(1L, 20L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("You have already applied for this job");

        verify(applicationRepository, never()).save(any());
    }

    // ==================== CANDIDATE APPLICATIONS TESTS ====================

    @Test
    void getCandidateApplications_ReturnsAllApplications() {
        // Given
        List<JobApplication> apps = Arrays.asList(testApplication);
        when(applicationRepository.findByCandidateId(20L)).thenReturn(apps);

        // When
        List<JobApplication> result = applicationService.getCandidateApplications(20L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCandidateId()).isEqualTo(20L);
        verify(applicationRepository).findByCandidateId(20L);
    }

    // ==================== JOB APPLICATIONS TESTS ====================

    @Test
    void getJobApplications_ReturnsAllApplications() {
        // Given
        List<JobApplication> apps = Arrays.asList(testApplication);
        when(applicationRepository.findByJobId(1L)).thenReturn(apps);

        // When
        List<JobApplication> result = applicationService.getJobApplications(1L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getJobId()).isEqualTo(1L);
        verify(applicationRepository).findByJobId(1L);
    }

    // ==================== UPDATE APPLICATION STATUS TESTS ====================

    @Test
    void updateApplicationStatus_WhenValid_ReturnsUpdatedApplication() {
        // Given
        testApplication.setId(1L);
        testApplication.setJobId(1L);
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(testApplication));
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));
        when(applicationRepository.save(any(JobApplication.class))).thenReturn(testApplication);

        // When
        JobApplication result = applicationService.updateApplicationStatus(1L, "ACCEPTED", 10L);

        // Then
        assertThat(result.getStatus()).isEqualTo("ACCEPTED");
        verify(applicationRepository).save(testApplication);
    }

    @Test
    void updateApplicationStatus_WhenNotEmployerJob_ThrowsException() {
        // Given
        testApplication.setId(1L);
        testApplication.setJobId(1L);
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(testApplication));
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));

        // When / Then
        assertThatThrownBy(() -> applicationService.updateApplicationStatus(1L, "ACCEPTED", 99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("You can only manage applications for jobs you posted");

        verify(applicationRepository, never()).save(any());
    }

    @Test
    void updateApplicationStatus_WhenApplicationNotFound_ThrowsException() {
        // Given
        when(applicationRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> applicationService.updateApplicationStatus(999L, "ACCEPTED", 10L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Application not found");

        verify(applicationRepository, never()).save(any());
    }

    // ==================== GET APPLICATIONS WITH CANDIDATES TESTS ====================

    @Test
    void getJobApplicationsWithCandidates_ReturnsEnrichedApplications() {
        // Given
        List<JobApplication> apps = Arrays.asList(testApplication);
        User candidate = new User();
        candidate.setId(20L);
        candidate.setEmail("john@example.com");
        CandidateProfile profile = new CandidateProfile();
        profile.setUserId(20L);
        profile.setFullName("John Doe");

        when(applicationRepository.findByJobId(1L)).thenReturn(apps);
        when(userRepository.findById(20L)).thenReturn(Optional.of(candidate));
        when(candidateProfileRepository.findByUserId(20L)).thenReturn(Optional.of(profile));

        // When
        List<ApplicationWithCandidateDTO> result = applicationService.getJobApplicationsWithCandidates(1L);

        // Then
        assertThat(result).hasSize(1);
        ApplicationWithCandidateDTO dto = result.get(0);
        assertThat(dto.getCandidateId()).isEqualTo(20L);
        assertThat(dto.getCandidateEmail()).isEqualTo("john@example.com");
        assertThat(dto.getCandidateName()).isEqualTo("John Doe");
        verify(applicationRepository).findByJobId(1L);
    }

    // ==================== STATISTICAL METHODS TESTS ====================

    @Test
    void getTotalApplications_ReturnsCount() {
        // Given
        when(applicationRepository.count()).thenReturn(100L);

        // When
        long result = applicationService.getTotalApplications();

        // Then
        assertThat(result).isEqualTo(100L);
    }

    @Test
    void countPendingApplications_ReturnsCount() {
        // Given
        when(applicationRepository.countByStatus("APPLIED")).thenReturn(50L);

        // When
        long result = applicationService.countPendingApplications();

        // Then
        assertThat(result).isEqualTo(50L);
    }

    @Test
    void getAverageMatchScore_WithData_ReturnsAverage() {
        // Given
        JobApplication app1 = new JobApplication();
        app1.setId(1L);
        app1.setMatchScore(80.0);

        JobApplication app2 = new JobApplication();
        app2.setId(2L);
        app2.setMatchScore(90.0);

        List<JobApplication> apps = Arrays.asList(app1, app2);
        when(applicationRepository.findAll()).thenReturn(apps);

        // When
        double result = applicationService.getAverageMatchScore();

        // Then
        assertThat(result).isEqualTo(85.0);
    }

    @Test
    void getAverageMatchScore_WithNullScores_ReturnsAverageOfValid() {
        // Given
        JobApplication app1 = new JobApplication();
        app1.setId(1L);
        app1.setMatchScore(80.0);

        JobApplication app2 = new JobApplication();
        app2.setId(2L);
        app2.setMatchScore(null);

        List<JobApplication> apps = Arrays.asList(app1, app2);
        when(applicationRepository.findAll()).thenReturn(apps);

        // When
        double result = applicationService.getAverageMatchScore();

        // Then
        assertThat(result).isEqualTo(80.0);
    }

    @Test
    void getAverageMatchScore_WithEmptyList_ReturnsZero() {
        // Given
        when(applicationRepository.findAll()).thenReturn(Arrays.asList());

        // When
        double result = applicationService.getAverageMatchScore();

        // Then
        assertThat(result).isZero();
    }

    // ==================== DELETE APPLICATION TESTS ====================

    @Test
    void deleteApplicationById_DeletesAndDoesNothing() {
        // Given
        doNothing().when(applicationRepository).deleteById(1L);

        // When
        applicationService.deleteApplicationById(1L);

        // Then
        verify(applicationRepository).deleteById(1L);
    }

    // ==================== GET ALL APPLICATIONS AS MAPS TESTS ====================

    @Test
    void getAllApplicationsAsMaps_ReturnsEnrichedMapList() {
        // Given
        JobApplication app = new JobApplication();
        app.setId(1L);
        app.setJobId(1L);
        app.setCandidateId(20L);
        app.setCoverLetter("Great candidate");
        app.setStatus("APPLIED");
        app.setMatchScore(85.5);

        JobPosting job = new JobPosting();
        job.setId(1L);
        job.setEmployerId(10L);
        job.setTitle("Software Engineer");
        job.setLocation("San Francisco");
        job.setSalaryMin(80000.0);
        job.setSalaryMax(120000.0);
        job.setJobType("FULL_TIME");
        job.setStatus("ACTIVE");
        job.setDescription("Great job");

        User employer = new User();
        employer.setId(10L);
        employer.setUsername("employer1");

        User candidate = new User();
        candidate.setId(20L);
        candidate.setUsername("john_doe");

        when(applicationRepository.findAll()).thenReturn(Arrays.asList(app));
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(job));
        when(userRepository.findById(10L)).thenReturn(Optional.of(employer));
        when(userRepository.findById(20L)).thenReturn(Optional.of(candidate));

        // When
        List<Map<String, Object>> result = applicationService.getAllApplicationsAsMaps();

        // Then
        assertThat(result).hasSize(1);
        Map<String, Object> map = result.get(0);
        assertThat(map.get("id")).isEqualTo(1L);
        assertThat(map.get("jobId")).isEqualTo(1L);
        assertThat(map.get("candidateId")).isEqualTo(20L);
        assertThat(map.get("coverLetter")).isEqualTo("Great candidate");

        // Verify job enrichment
        @SuppressWarnings("unchecked")
        Map<String, Object> jobMap = (Map<String, Object>) map.get("job");
        assertThat(jobMap.get("title")).isEqualTo("Software Engineer");

        // Verify employer enrichment
        @SuppressWarnings("unchecked")
        Map<String, Object> employerMap = (Map<String, Object>) jobMap.get("employer");
        assertThat(employerMap.get("username")).isEqualTo("employer1");

        // Verify candidate enrichment
        @SuppressWarnings("unchecked")
        Map<String, Object> candidateMap = (Map<String, Object>) map.get("candidate");
        assertThat(candidateMap.get("username")).isEqualTo("john_doe");
    }
}