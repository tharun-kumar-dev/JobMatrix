package com.jobmatrix.repository;

import com.jobmatrix.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link JobApplication} entities.
 *
 * <p>Custom queries:
 * <ul>
 *   <li>{@code findByCandidateId} - all applications by a specific candidate
 *       (used for "my applications" view)</li>
 *   <li>{@code findByJobId} - all applications for a specific job
 *       (used by employers to review applicants)</li>
 *   <li>{@code findByJobIdAndCandidateId} - checks if a candidate has already
 *       applied to a job (prevents duplicate applications)</li>
 *   <li>{@code countByJobId} - denormalized counter for application count on
 *       the job posting (incremented on apply)</li>
 *   <li>{@code countByStatus} - used by admin analytics</li>
 * </ul>
 *
 * <p>Indexes on {@code job_id}, {@code candidate_id}, and {@code status}
 * (defined on the entity) make these queries efficient.
 */
@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByCandidateId(Long candidateId);
    List<JobApplication> findByJobId(Long jobId);
    Optional<JobApplication> findByJobIdAndCandidateId(Long jobId, Long candidateId);
    long countByJobId(Long jobId);
    long countByStatus(String status);
}