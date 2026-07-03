package com.portfolio.module.educational.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface EducationalSectionConfigRepository extends BaseRepository<EducationalSectionConfig, UUID> {

    Optional<EducationalSectionConfig> findBySectionTypeAndDeletedFalse(Integer sectionType);

    boolean existsBySectionTypeAndDeletedFalse(Integer sectionType);
}
