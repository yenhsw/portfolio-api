package com.portfolio.module.auth.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;

public interface AdminUserRepository extends BaseRepository<AdminUser, java.util.UUID> {

    Optional<AdminUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
