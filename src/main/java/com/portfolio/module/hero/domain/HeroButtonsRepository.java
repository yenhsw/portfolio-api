package com.portfolio.module.hero.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface HeroButtonsRepository extends BaseRepository<HeroButtons, UUID> {

    Optional<HeroButtons> findBySectionTypeAndDeletedFalse(Integer sectionType);

    boolean existsBySectionTypeAndDeletedFalse(Integer sectionType);
}
