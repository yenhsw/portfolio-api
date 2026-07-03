package com.portfolio.module.experience.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface ExperienceSectionConfigRepository extends BaseRepository<ExperienceSectionConfig, UUID> {

    Optional<ExperienceSectionConfig> findBySectionTypeAndDeletedFalse(Integer sectionType);

    boolean existsBySectionTypeAndDeletedFalse(Integer sectionType);
}
