package io.github.reonf.languageapp.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * A row of the {@code users} table. Named AppUser to avoid confusion with Spring Security's User. Rows are created by
 * {@link UserRepository#insertIfAbsent}, so the database fills in id, plan and created_at.
 */
@Entity
@Table(name = "users")
public class AppUser {

    @Id
    private UUID id;

    @Column(name = "auth0_subject", nullable = false, updatable = false)
    private String auth0Subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Plan plan;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** For JPA only. */
    protected AppUser() {}

    public UUID getId() {
        return id;
    }

    public String getAuth0Subject() {
        return auth0Subject;
    }

    public Plan getPlan() {
        return plan;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
