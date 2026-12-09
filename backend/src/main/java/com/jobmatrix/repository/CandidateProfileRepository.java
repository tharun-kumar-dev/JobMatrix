package com.jobmatrix.repository;

import com.jobmatrix.model.CandidateProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for {@link CandidateProfile} entities.
 *
 * <p>Custom query:
 * <ul>
 *   <li>{@code findByUserId} - loads the profile for a specific candidate user.
 *       The unique index on {@code user_id} makes this a fast lookup.</li>
 * </ul>
 */
@Repository
public interface CandidateProfileRepository extends JpaRepository<CandidateProfile, Long> {
    Optional<CandidateProfile> findByUserId(Long userId);
}