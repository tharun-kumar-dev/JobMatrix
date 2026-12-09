package com.jobmatrix.repository;

import com.jobmatrix.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for {@link User} entities.
 *
 * <p>Provides the standard CRUD from {@code JpaRepository} plus custom
 * finders used during authentication and registration:
 * <ul>
 *   <li>{@code findByUsername} - used by CustomUserDetailService for login</li>
 *   <li>{@code findByEmail} - used to check email uniqueness on register</li>
 *   <li>{@code existsByUsername/existsByEmail} - fast existence checks</li>
 * </ul>
 *
 * <p>Unique indexes on username and email (defined on the entity) make these
 * queries efficient.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}