package com.jobmatrix.service;

import com.jobmatrix.model.JobPosting;
import com.jobmatrix.repository.JobPostingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for JobService.
 * Tests job posting CRUD operations, search, and status management.
 */
@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobPostingRepository jobPostingRepository;

    @InjectMocks
    private JobService jobService;

    private JobPosting testJob;

    @BeforeEach
    void setUp() {
        testJob = new JobPosting();
        testJob.setId(1L);
        testJob.setEmployerId(10L);
        testJob.setTitle("Software Engineer");
        testJob.setDescription("Great job");
        testJob.setRequirements("Java, Spring");
        testJob.setSkillsRequired("Java, Spring Boot, MySQL");
        testJob.setSalaryMin(80000.0);
        testJob.setSalaryMax(120000.0);
        testJob.setLocation("San Francisco");
        testJob.setJobType("FULL_TIME");
        testJob.setStatus("ACTIVE");
        testJob.setApplicationCount(0);
        testJob.setAverageRating(0.0);
    }

    // ==================== GET ALL ACTIVE JOBS TESTS ====================

    @Test
    void getAllActiveJobs_ReturnsActiveJobs() {
        // Given
        JobPosting job2 = new JobPosting();
        job2.setId(2L);
        job2.setStatus("ACTIVE");
        List<JobPosting> activeJobs = Arrays.asList(testJob, job2);

        when(jobPostingRepository.findByStatus("ACTIVE")).thenReturn(activeJobs);

        // When
        List<JobPosting> result = jobService.getAllActiveJobs();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(job -> "ACTIVE".equals(job.getStatus()));
        verify(jobPostingRepository).findByStatus("ACTIVE");
    }

    @Test
    void getAllActiveJobs_WhenNoneActive_ReturnsEmptyList() {
        // Given
        when(jobPostingRepository.findByStatus("ACTIVE")).thenReturn(Arrays.asList());

        // When
        List<JobPosting> result = jobService.getAllActiveJobs();

        // Then
        assertThat(result).isEmpty();
    }

    // ==================== GET JOBS BY EMPLOYER TESTS ====================

    @Test
    void getJobsByEmployer_ReturnsEmployerJobs() {
        // Given
        JobPosting job2 = new JobPosting();
        job2.setId(2L);
        job2.setEmployerId(10L);
        List<JobPosting> employerJobs = Arrays.asList(testJob, job2);

        when(jobPostingRepository.findByEmployerId(10L)).thenReturn(employerJobs);

        // When
        List<JobPosting> result = jobService.getJobsByEmployer(10L);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(job -> job.getEmployerId().equals(10L));
        verify(jobPostingRepository).findByEmployerId(10L);
    }

    // ==================== SEARCH JOBS TESTS ====================

    @Test
    void searchJobs_WithAllFilters_ReturnsMatchingJobs() {
        // Given
        List<JobPosting> searchResults = Arrays.asList(testJob);
        when(jobPostingRepository.searchJobs("Software", "San Francisco", "FULL_TIME", 70000.0))
                .thenReturn(searchResults);

        // When
        List<JobPosting> result = jobService.searchJobs("Software", "San Francisco", "FULL_TIME", 70000.0);

        // Then
        assertThat(result).hasSize(1);
        verify(jobPostingRepository).searchJobs("Software", "San Francisco", "FULL_TIME", 70000.0);
    }

    @Test
    void searchJobs_WithNullFilters_PassesNullToRepository() {
        // Given
        when(jobPostingRepository.searchJobs(null, null, null, null)).thenReturn(Arrays.asList(testJob));

        // When
        List<JobPosting> result = jobService.searchJobs(null, null, null, null);

        // Then
        assertThat(result).hasSize(1);
        verify(jobPostingRepository).searchJobs(null, null, null, null);
    }

    // ==================== GET JOB BY ID TESTS ====================

    @Test
    void getJobById_WhenExists_ReturnsOptionalWithJob() {
        // Given
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));

        // When
        Optional<JobPosting> result = jobService.getJobById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
        verify(jobPostingRepository).findById(1L);
    }

    @Test
    void getJobById_WhenNotExists_ReturnsEmptyOptional() {
        // Given
        when(jobPostingRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<JobPosting> result = jobService.getJobById(999L);

        // Then
        assertThat(result).isEmpty();
    }

    // ==================== CREATE JOB TESTS ====================

    @Test
    void createJob_SetsEmployerIdAndStatusAndSaves() {
        // Given
        JobPosting newJob = new JobPosting();
        newJob.setTitle("New Job");
        newJob.setDescription("Description");

        JobPosting savedJob = new JobPosting();
        savedJob.setId(5L);
        savedJob.setEmployerId(10L);
        savedJob.setTitle("New Job");
        savedJob.setStatus("ACTIVE");
        when(jobPostingRepository.save(any(JobPosting.class))).thenReturn(savedJob);

        // When
        JobPosting result = jobService.createJob(newJob, 10L);

        // Then
        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getEmployerId()).isEqualTo(10L);
        assertThat(result.getStatus()).isEqualTo("ACTIVE");

        ArgumentCaptor<JobPosting> captor = ArgumentCaptor.forClass(JobPosting.class);
        verify(jobPostingRepository).save(captor.capture());
        assertThat(captor.getValue().getEmployerId()).isEqualTo(10L);
        assertThat(captor.getValue().getStatus()).isEqualTo("ACTIVE");
    }

    // ==================== UPDATE JOB TESTS ====================

    @Test
    void updateJob_WhenOwner_UpdatesAndReturnsJob() {
        // Given
        JobPosting existingJob = new JobPosting();
        existingJob.setId(1L);
        existingJob.setEmployerId(10L);
        existingJob.setTitle("Old Title");

        JobPosting updatedData = new JobPosting();
        updatedData.setTitle("New Title");
        updatedData.setDescription("New Description");
        updatedData.setRequirements("New Reqs");
        updatedData.setSkillsRequired("New Skills");
        updatedData.setSalaryMin(90000.0);
        updatedData.setSalaryMax(130000.0);
        updatedData.setLocation("New York");
        updatedData.setJobType("PART_TIME");
        updatedData.setStatus("INACTIVE");

        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(existingJob));
        when(jobPostingRepository.save(any(JobPosting.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Optional<JobPosting> result = jobService.updateJob(1L, updatedData, 10L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("New Title");
        assertThat(result.get().getDescription()).isEqualTo("New Description");
        assertThat(result.get().getRequirements()).isEqualTo("New Reqs");
        assertThat(result.get().getSkillsRequired()).isEqualTo("New Skills");
        assertThat(result.get().getSalaryMin()).isEqualTo(90000.0);
        assertThat(result.get().getSalaryMax()).isEqualTo(130000.0);
        assertThat(result.get().getLocation()).isEqualTo("New York");
        assertThat(result.get().getJobType()).isEqualTo("PART_TIME");
        assertThat(result.get().getStatus()).isEqualTo("INACTIVE");
        verify(jobPostingRepository).save(any(JobPosting.class));
    }

    @Test
    void updateJob_WhenNotOwner_ThrowsRuntimeException() {
        // Given
        JobPosting existingJob = new JobPosting();
        existingJob.setId(1L);
        existingJob.setEmployerId(10L);
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(existingJob));

        // When / Then
        assertThatThrownBy(() -> jobService.updateJob(1L, new JobPosting(), 20L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Access denied");

        verify(jobPostingRepository, never()).save(any());
    }

    @Test
    void updateJob_WhenNotFound_ReturnsEmptyOptional() {
        // Given
        when(jobPostingRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<JobPosting> result = jobService.updateJob(999L, new JobPosting(), 10L);

        // Then
        assertThat(result).isEmpty();
    }

    // ==================== DELETE JOB TESTS ====================

    @Test
    void deleteJob_WhenOwner_DeletesAndReturnsTrue() {
        // Given
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));

        // When
        boolean result = jobService.deleteJob(1L, 10L);

        // Then
        assertThat(result).isTrue();
        verify(jobPostingRepository).delete(testJob);
    }

    @Test
    void deleteJob_WhenNotOwner_ThrowsRuntimeException() {
        // Given
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));

        // When / Then
        assertThatThrownBy(() -> jobService.deleteJob(1L, 20L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Access denied");

        verify(jobPostingRepository, never()).delete(any());
    }

    @Test
    void deleteJob_WhenNotFound_ReturnsFalse() {
        // Given
        when(jobPostingRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        boolean result = jobService.deleteJob(999L, 10L);

        // Then
        assertThat(result).isFalse();
    }

    // ==================== ADMIN DELETE JOB TESTS ====================

    @Test
    void deleteJobById_WhenExists_DeletesAndReturnsTrue() {
        // Given
        when(jobPostingRepository.existsById(1L)).thenReturn(true);

        // When
        boolean result = jobService.deleteJobById(1L);

        // Then
        assertThat(result).isTrue();
        verify(jobPostingRepository).deleteById(1L);
    }

    @Test
    void deleteJobById_WhenNotExists_ReturnsFalse() {
        // Given
        when(jobPostingRepository.existsById(999L)).thenReturn(false);

        // When
        boolean result = jobService.deleteJobById(999L);

        // Then
        assertThat(result).isFalse();
        verify(jobPostingRepository, never()).deleteById(anyLong());
    }

    // ==================== UTILITY METHOD TESTS ====================

    @Test
    void existsById_WhenExists_ReturnsTrue() {
        // Given
        when(jobPostingRepository.existsById(1L)).thenReturn(true);

        // When
        boolean result = jobService.existsById(1L);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void isOwner_WhenOwner_ReturnsTrue() {
        // Given
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));

        // When
        boolean result = jobService.isOwner(1L, 10L);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void isOwner_WhenNotOwner_ReturnsFalse() {
        // Given
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));

        // When
        boolean result = jobService.isOwner(1L, 20L);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void isOwner_WhenJobNotFound_ReturnsFalse() {
        // Given
        when(jobPostingRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        boolean result = jobService.isOwner(999L, 10L);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void getAllJobs_ReturnsAllJobs() {
        // Given
        JobPosting inactiveJob = new JobPosting();
        inactiveJob.setId(2L);
        inactiveJob.setStatus("INACTIVE");
        when(jobPostingRepository.findAll()).thenReturn(Arrays.asList(testJob, inactiveJob));

        // When
        List<JobPosting> result = jobService.getAllJobs();

        // Then
        assertThat(result).hasSize(2);
    }

    @Test
    void getTotalJobs_ReturnsCount() {
        // Given
        when(jobPostingRepository.count()).thenReturn(42L);

        // When
        long result = jobService.getTotalJobs();

        // Then
        assertThat(result).isEqualTo(42L);
    }

    @Test
    void countActiveJobs_ReturnsCount() {
        // Given
        when(jobPostingRepository.countByStatus("ACTIVE")).thenReturn(15L);

        // When
        long result = jobService.countActiveJobs();

        // Then
        assertThat(result).isEqualTo(15L);
    }

    @Test
    void incrementApplicationCount_WhenJobExists_IncrementsAndSaves() {
        // Given
        testJob.setApplicationCount(5);
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));

        // When
        jobService.incrementApplicationCount(1L);

        // Then
        assertThat(testJob.getApplicationCount()).isEqualTo(6);
        verify(jobPostingRepository).save(testJob);
    }

    @Test
    void incrementApplicationCount_WhenJobNotExists_DoesNothing() {
        // Given
        when(jobPostingRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        jobService.incrementApplicationCount(999L);

        // Then
        verify(jobPostingRepository, never()).save(any());
    }

    @Test
    void updateAverageRating_WhenJobExists_UpdatesAndSaves() {
        // Given
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));

        // When
        jobService.updateAverageRating(1L, 4.5);

        // Then
        assertThat(testJob.getAverageRating()).isEqualTo(4.5);
        verify(jobPostingRepository).save(testJob);
    }

    @Test
    void updateAverageRating_WhenJobNotExists_DoesNothing() {
        // Given
        when(jobPostingRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        jobService.updateAverageRating(999L, 4.5);

        // Then
        verify(jobPostingRepository, never()).save(any());
    }
}