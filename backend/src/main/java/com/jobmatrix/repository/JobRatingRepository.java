package com.jobmatrix.repository;

import com.jobmatrix.model.JobRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for {@link JobRating} entities.
 *
 * <p>Custom queries:
 * <ul>
 *   <li>{@code findByJobId} - all ratings for a specific job (public read)</li>
 *   <li>{@code findByJobIdAndUserId} - checks if a user has already rated
 *       a job (prevents duplicate ratings)</li>
 * </ul>
 *
 * <p>Indexes on {@code job_id} and {@code user_id} (defined on the entity)
 * make these queries efficient.
 */
@Repository
public interface JobRatingRepository extends JpaRepository<JobRating, Long> {
    List<JobRating> findByJobId(Long jobId);
    java.util.Optional<JobRating> findByJobIdAndUserId(Long jobId, Long userId);
}