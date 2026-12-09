package com.jobmatrix.repository;

import com.jobmatrix.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for {@link Role} entities.
 *
 * <p>Custom query:
 * <ul>
 *   <li>{@code findByName} - finds a role by its name (e.g. "ROLE_CANDIDATE").
 *       Used during registration to assign the requested role, creating it if
 *       it doesn't exist yet.</li>
 * </ul>
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}