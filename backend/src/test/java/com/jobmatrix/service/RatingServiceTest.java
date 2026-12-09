package com.jobmatrix.service;

import com.jobmatrix.model.JobPosting;
import com.jobmatrix.model.JobRating;
import com.jobmatrix.repository.JobPostingRepository;
import com.jobmatrix.repository.JobRatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RatingService.
 * Tests job rating functionality including adding ratings and computing averages.
 */
@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private JobRatingRepository ratingRepository;

    @Mock
    private JobPostingRepository jobPostingRepository;

    @InjectMocks
    private RatingService ratingService;

    private JobPosting testJob;

    @BeforeEach
    void setUp() {
        testJob = new JobPosting();
        testJob.setId(1L);
        testJob.setTitle("Software Engineer");
        testJob.setAverageRating(0.0);
    }

    // ==================== ADD RATING TESTS ====================

    @Test
    void addRating_WithValidData_CreatesRatingAndUpdatesJob() {
        // Given
        when(jobPostingRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByJobIdAndUserId(1L, 10L)).thenReturn(Optional.empty());
        when(ratingRepository.save(any(JobRating.class))).thenAnswer(inv -> {
            JobRating rating = inv.getArgument(0);
            rating.setId(1L);
            return rating;
        });
        when(ratingRepository.findByJobId(1L)).thenReturn(Arrays.asList());
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));
        when(jobPostingRepository.save(any(JobPosting.class))).thenReturn(testJob);

        // When
        Object result = ratingService.addRating(1L, 10L, 5, "Great job!");

        // Then
        assertThat(result).isInstanceOf(JobRating.class);
        JobRating rating = (JobRating) result;
        assertThat(rating.getJobId()).isEqualTo(1L);
        assertThat(rating.getUserId()).isEqualTo(10L);
        assertThat(rating.getRating()).isEqualTo(5);
        assertThat(rating.getComment()).isEqualTo("Great job!");
        verify(ratingRepository).save(any(JobRating.class));
        verify(jobPostingRepository).findById(1L);
        verify(jobPostingRepository).save(any(JobPosting.class));
    }

    @Test
    void addRating_WithNullJobId_ReturnsErrorMessage() {
        // When
        Object result = ratingService.addRating(null, 10L, 5, "Comment");

        // Then
        assertThat(result).isInstanceOf(String.class);
        assertThat(result).isEqualTo("jobId is required");
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void addRating_WithNullRating_ReturnsErrorMessage() {
        // When
        Object result = ratingService.addRating(1L, 10L, null, "Comment");

        // Then
        assertThat(result).isInstanceOf(String.class);
        assertThat(result).isEqualTo("Invalid rating. Rating must be between 1 and 5");
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void addRating_WithRatingBelowRange_ReturnsErrorMessage() {
        // When
        Object result = ratingService.addRating(1L, 10L, 0, "Comment");

        // Then
        assertThat(result).isInstanceOf(String.class);
        assertThat(result).isEqualTo("Invalid rating. Rating must be between 1 and 5");
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void addRating_WithRatingAboveRange_ReturnsErrorMessage() {
        // When
        Object result = ratingService.addRating(1L, 10L, 6, "Comment");

        // Then
        assertThat(result).isInstanceOf(String.class);
        assertThat(result).isEqualTo("Invalid rating. Rating must be between 1 and 5");
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void addRating_WhenJobNotExists_ReturnsErrorMessage() {
        // Given
        when(jobPostingRepository.existsById(999L)).thenReturn(false);

        // When
        Object result = ratingService.addRating(999L, 10L, 5, "Great job!");

        // Then
        assertThat(result).isInstanceOf(String.class);
        assertThat(result).isEqualTo("Job not found");
        verify(ratingRepository, never()).findByJobIdAndUserId(any(), any());
    }

    @Test
    void addRating_WhenAlreadyRated_ReturnsErrorMessage() {
        // Given
        when(jobPostingRepository.existsById(1L)).thenReturn(true);
        JobRating existingRating = new JobRating();
        existingRating.setId(1L);
        when(ratingRepository.findByJobIdAndUserId(1L, 10L)).thenReturn(Optional.of(existingRating));

        // When
        Object result = ratingService.addRating(1L, 10L, 5, "Comment");

        // Then
        assertThat(result).isInstanceOf(String.class);
        assertThat(result).isEqualTo("You have already rated this job");
        verify(ratingRepository, never()).save(any());
    }

    // ==================== GET JOB RATINGS TESTS ====================

    @Test
    void getJobRatings_WhenRatingsExist_ReturnsAllRatings() {
        // Given
        List<JobRating> ratings = Arrays.asList(
                createRating(1L, 10L, 5),
                createRating(2L, 11L, 4),
                createRating(3L, 12L, 3)
        );
        when(ratingRepository.findByJobId(1L)).thenReturn(ratings);

        // When
        List<JobRating> result = ratingService.getJobRatings(1L);

        // Then
        assertThat(result).hasSize(3);
        verify(ratingRepository).findByJobId(1L);
    }

    @Test
    void getJobRatings_WhenNoRatings_ReturnsEmptyList() {
        // Given
        when(ratingRepository.findByJobId(99L)).thenReturn(Arrays.asList());

        // When
        List<JobRating> result = ratingService.getJobRatings(99L);

        // Then
        assertThat(result).isEmpty();
    }

    // ==================== UPDATE AVERAGE RATING TESTS ====================

    @Test
    void updateAverageRating_WhenJobExists_ComputesAndStoresAverage() {
        // Given
        List<JobRating> ratings = Arrays.asList(
                createRating(1L, 5),
                createRating(2L, 4),
                createRating(3L, 3)
        );
        ratings.get(0).setId(1L);
        ratings.get(1).setId(2L);
        ratings.get(2).setId(3L);

        when(ratingRepository.findByJobId(1L)).thenReturn(ratings);
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(testJob));
        when(jobPostingRepository.save(any(JobPosting.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        ratingService.updateAverageRating(1L);

        // Then
        // Average of 5, 4, 3 = 4.0
        assertThat(testJob.getAverageRating()).isEqualTo(4.0);
        verify(ratingRepository).findByJobId(1L);
        verify(jobPostingRepository).save(testJob);
    }

    @Test
    void updateAverageRating_WithNoRatings_SetsAverageToZero() {
        // Given
        when(ratingRepository.findByJobId(99L)).thenReturn(Arrays.asList());
        when(jobPostingRepository.findById(99L)).thenReturn(Optional.of(testJob));

        // When
        ratingService.updateAverageRating(99L);

        // Then
        assertThat(testJob.getAverageRating()).isZero();
    }

    // ==================== HAS RATED TESTS ====================

    @Test
    void hasRated_WhenUserHasRated_ReturnsTrue() {
        // Given
        JobRating existingRating = new JobRating();
        when(ratingRepository.findByJobIdAndUserId(1L, 10L)).thenReturn(Optional.of(existingRating));

        // When
        boolean result = ratingService.hasRated(1L, 10L);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void hasRated_WhenUserHasNotRated_ReturnsFalse() {
        // Given
        when(ratingRepository.findByJobIdAndUserId(1L, 99L)).thenReturn(Optional.empty());

        // When
        boolean result = ratingService.hasRated(1L, 99L);

        // Then
        assertThat(result).isFalse();
    }

    // ==================== GET RATING TESTS ====================

    @Test
    void getRating_WhenExists_ReturnsRating() {
        // Given
        JobRating rating = createRating(1L, 10L, 5);
        rating.setId(1L);
        when(ratingRepository.findByJobIdAndUserId(1L, 10L)).thenReturn(Optional.of(rating));

        // When
        Optional<JobRating> result = ratingService.getRating(1L, 10L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getRating()).isEqualTo(5);
    }

    @Test
    void getRating_WhenNotExists_ReturnsEmpty() {
        // Given
        when(ratingRepository.findByJobIdAndUserId(1L, 99L)).thenReturn(Optional.empty());

        // When
        Optional<JobRating> result = ratingService.getRating(1L, 99L);

        // Then
        assertThat(result).isEmpty();
    }

    // ==================== HELPER METHODS ====================

    private JobRating createRating(Long jobId, int rating) {
        JobRating r = new JobRating();
        r.setJobId(jobId);
        r.setUserId(10L);
        r.setRating(rating);
        r.setComment("Test comment");
        return r;
    }

    private JobRating createRating(Long jobId, Long userId, int rating) {
        JobRating r = new JobRating();
        r.setJobId(jobId);
        r.setUserId(userId);
        r.setRating(rating);
        r.setComment("Test comment");
        return r;
    }
}