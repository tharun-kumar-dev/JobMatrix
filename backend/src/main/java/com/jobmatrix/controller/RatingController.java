package com.jobmatrix.controller;

import com.jobmatrix.model.JobRating;
import com.jobmatrix.service.CurrentUserService;
import com.jobmatrix.service.RatingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for job ratings.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>POST /api/ratings - authenticated candidate adds a rating (1-5) for a job</li>
 *   <li>GET /api/ratings/job/{jobId} - public read of all ratings for a job</li>
 * </ul>
 *
 * <p>Security: the user id is always derived from the authenticated JWT.
 * A candidate cannot rate on behalf of another user. Only one rating per
 * (job, user) pair is allowed - duplicates are rejected with 400.
 *
 * <p>When a rating is saved, the job's {@code averageRating} is recomputed
 * and stored denormalized on the {@link JobPosting} for fast dashboard reads.
 */
@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;
    private final CurrentUserService currentUserService;

    public RatingController(RatingService ratingService,
                            CurrentUserService currentUserService) {
        this.ratingService = ratingService;
        this.currentUserService = currentUserService;
    }

    /**
     * Add a rating for a job.
     *
     * <p>Validates: jobId present, rating 1-5, job exists, user hasn't rated yet.
     * On success, recomputes the job's average rating and returns the saved rating.
     */
    @PostMapping
    @PreAuthorize("hasRole('CANDIDATE')")
    @Transactional
    public ResponseEntity<?> addRating(@RequestBody JobRating rating) {
        // Validate rating input
        if (rating.getJobId() == null) {
            return ResponseEntity.badRequest().body("jobId is required");
        }

        // Only candidates may rate jobs — the user id is taken from the authenticated user,
        // never from the request body, so a user cannot rate on behalf of another.
        Long userId = currentUserService.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(401).body("Unable to determine authenticated user");
        }

        Object result = ratingService.addRating(
                rating.getJobId(),
                userId,
                rating.getRating(),
                rating.getComment()
        );

        if (result instanceof JobRating) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<JobRating>> getJobRatings(@PathVariable Long jobId) {
        return ResponseEntity.ok(ratingService.getJobRatings(jobId));
    }

    @GetMapping("/my-rating/{jobId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<?> getMyRatingForJob(@PathVariable Long jobId) {
        Long userId = currentUserService.getCurrentUserId();
        return ratingService.getRating(jobId, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.ok(null));
    }
}