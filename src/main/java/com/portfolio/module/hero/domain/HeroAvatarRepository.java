package com.portfolio.module.hero.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface HeroAvatarRepository extends BaseRepository<HeroAvatar, UUID> {

    Optional<HeroAvatar> findBySectionTypeAndDeletedFalse(Integer sectionType);

    boolean existsBySectionTypeAndDeletedFalse(Integer sectionType);
}
