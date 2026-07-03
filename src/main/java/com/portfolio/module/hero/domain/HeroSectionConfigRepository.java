package com.portfolio.module.hero.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface HeroSectionConfigRepository extends BaseRepository<HeroSectionConfig, UUID> {

    Optional<HeroSectionConfig> findBySectionTypeAndDeletedFalse(Integer sectionType);

    boolean existsBySectionTypeAndDeletedFalse(Integer sectionType);
}
