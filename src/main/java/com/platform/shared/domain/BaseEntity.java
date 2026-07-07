package com.platform.shared.domain;

import com.platform.shared.id.Uuid7;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.UUID;

/**
 * Root of every persistent entity: a pre-assigned UUIDv7 id, an optimistic-lock version, and
 * UTC timestamps (design 4.1 cross-cutting conventions).
 *
 * <p>Because ids are assigned client-side (not DB-generated), this implements
 * {@link Persistable} with a transient {@code isNew} flag so Spring Data issues a plain INSERT
 * for new rows instead of a wasteful SELECT-then-INSERT merge.
 */
@MappedSuperclass
public abstract class BaseEntity implements Persistable<UUID> {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id = Uuid7.next();

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Transient
    private boolean persisted = false;

    @Override
    public UUID getId() {
        return id;
    }

    /** Replace the generated id (only meaningful before persistence, e.g. deterministic tests). */
    protected void assignId(UUID id) {
        this.id = id;
    }

    @Override
    public boolean isNew() {
        return !persisted;
    }

    public long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @PostLoad
    @PostPersist
    void markPersisted() {
        this.persisted = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BaseEntity other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}
