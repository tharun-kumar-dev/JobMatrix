package com.jobmatrix.repository;

import com.jobmatrix.model.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for {@link JobPosting} entities.
 *
 * <p>Custom queries:
 * <ul>
 *   <li>{@code findByEmployerId} - all jobs posted by a specific employer
 *       (includes inactive jobs, used for employer dashboard)</li>
 *   <li>{@code searchJobs} - dynamic search with optional filters. All
 *       parameters are nullable; the query uses a {@code :param IS NULL OR ...}
 *       pattern so each filter is applied only when provided. Only ACTIVE jobs
 *       are returned so candidates don't see closed listings.</li>
 *   <li>{@code findByStatus} / {@code countByStatus} - used by admin analytics
 *       and the public job list endpoint (which filters to ACTIVE).</li>
 * </ul>
 *
 * <p>Indexes on {@code employer_id}, {@code status}, and {@code created_at}
 * (defined on the entity) make these queries efficient.
 */
@Repository
public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {
    List<JobPosting> findByEmployerId(Long employerId);

    long countByEmployerId(Long employerId);

    @Query("SELECT j FROM JobPosting j WHERE " +
           "(:title IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:jobType IS NULL OR j.jobType = :jobType) AND " +
           "(:minSalary IS NULL OR j.salaryMin >= :minSalary) AND " +
           "(j.status = 'ACTIVE')")
    List<JobPosting> searchJobs(@Param("title") String title,
                                @Param("location") String location,
                                @Param("jobType") String jobType,
                                @Param("minSalary") Double minSalary);

    List<JobPosting> findByStatus(String status);

    long countByStatus(String status);
}