package com.portfolio.module.auth.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends BaseRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHashAndDeletedFalse(String tokenHash);
}
