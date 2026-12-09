package com.jobmatrix.model;

import jakarta.persistence.*;

/**
 * A permission role. Roles are stored in their own table and linked to users
 * via a many-to-many ({@code user_roles}) join table.
 *
 * <p>Role names follow the Spring Security convention "ROLE_*" so they can be
 * used directly with {@code hasRole(...)} and {@code @PreAuthorize}. The set
 * is small and stable (candidate, employer, admin), so it is loaded eagerly
 * on the user and cached by Spring Security for the lifetime of a JWT.
 */
@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    public Role() {
    }

    public Role(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}