package com.platform.auth.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface CredentialRepository extends JpaRepository<Credential, UUID> {
    Optional<Credential> findByUserId(UUID userId);
}

interface SessionMetadataRepository extends JpaRepository<SessionMetadata, UUID> {
    List<SessionMetadata> findByUserIdAndRevokedAtIsNull(UUID userId);
}

interface MfaEnrollmentRepository extends JpaRepository<MfaEnrollment, UUID> {
    Optional<MfaEnrollment> findByUserId(UUID userId);
}
