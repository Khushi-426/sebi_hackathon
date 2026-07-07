package com.platform.user.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface UserRoleRepository extends JpaRepository<UserRoleAssignment, UUID> {

    List<UserRoleAssignment> findByUserId(UUID userId);

    boolean existsByUserIdAndRoleAndFilingId(UUID userId, com.platform.user.api.RoleType role, UUID filingId);
}
