package com.jobmatrix.service;

import com.jobmatrix.model.JobPosting;
import com.jobmatrix.model.JobRating;
import com.jobmatrix.repository.JobPostingRepository;
import com.jobmatrix.repository.JobRatingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for job rating operations.
 *
 * <p>This service encapsulates all business logic related to:
 * <ul>
 *   <li>Adding and updating job ratings</li>
 *   <li>Computing average ratings</li>
 *   <li>Preventing duplicate ratings</li>
 * </ul>
 */
@Service
public class RatingService {

    private final JobRatingRepository ratingRepository;
    private final JobPostingRepository jobPostingRepository;

    public RatingService(JobRatingRepository ratingRepository,
                         JobPostingRepository jobPostingRepository) {
        this.ratingRepository = ratingRepository;
        this.jobPostingRepository = jobPostingRepository;
    }

    /**
     * Add a rating for a job.
     *
     * @param jobId the id of the job
     * @param userId the id of the user rating the job
     * @param rating the rating value (1-5)
     * @param comment optional comment
     * @return the saved rating or error message
     */
    @Transactional
    public Object addRating(Long jobId, Long userId, Integer rating, String comment) {
        if (jobId == null) {
            return "jobId is required";
        }

        if (rating == null || rating < 1 || rating > 5) {
            return "Invalid rating. Rating must be between 1 and 5";
        }

        if (!jobPostingRepository.existsById(jobId)) {
            return "Job not found";
        }

        // Check if user has already rated this job
        if (ratingRepository.findByJobIdAndUserId(jobId, userId).isPresent()) {
            return "You have already rated this job";
        }

        JobRating jobRating = new JobRating();
        jobRating.setJobId(jobId);
        jobRating.setUserId(userId);
        jobRating.setRating(rating);
        jobRating.setComment(comment);

        JobRating savedRating = ratingRepository.save(jobRating);

        // Update Job Average Rating
        updateAverageRating(jobId);

        return savedRating;
    }

    /**
     * Get all ratings for a job.
     *
     * @param jobId the id of the job
     * @return list of ratings
     */
    @Transactional(readOnly = true)
    public List<JobRating> getJobRatings(Long jobId) {
        return ratingRepository.findByJobId(jobId);
    }

    /**
     * Update the average rating for a job.
     *
     * @param jobId the id of the job
     */
    @Transactional
    public void updateAverageRating(Long jobId) {
        List<JobRating> ratings = ratingRepository.findByJobId(jobId);
        double avg = ratings.stream()
                .mapToInt(JobRating::getRating)
                .average()
                .orElse(0.0);

        jobPostingRepository.findById(jobId).ifPresent(job -> {
            job.setAverageRating(Math.round(avg * 10.0) / 10.0);
            jobPostingRepository.save(job);
        });
    }

    /**
     * Check if a user has already rated a job.
     */
    @Transactional(readOnly = true)
    public boolean hasRated(Long jobId, Long userId) {
        return ratingRepository.findByJobIdAndUserId(jobId, userId).isPresent();
    }

    /**
     * Get a specific rating by job and user.
     */
    @Transactional(readOnly = true)
    public java.util.Optional<JobRating> getRating(Long jobId, Long userId) {
        return ratingRepository.findByJobIdAndUserId(jobId, userId);
    }
}