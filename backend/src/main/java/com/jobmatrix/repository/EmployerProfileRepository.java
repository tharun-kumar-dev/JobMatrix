package com.jobmatrix.repository;

import com.jobmatrix.model.EmployerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for {@link EmployerProfile} entities.
 *
 * <p>Custom query:
 * <ul>
 *   <li>{@code findByUserId} - loads the profile for a specific employer user.
 *       The unique index on {@code user_id} makes this a fast lookup.</li>
 * </ul>
 */
@Repository
public interface EmployerProfileRepository extends JpaRepository<EmployerProfile, Long> {
    Optional<EmployerProfile> findByUserId(Long userId);
}