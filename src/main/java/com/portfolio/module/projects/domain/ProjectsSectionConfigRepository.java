package com.portfolio.module.projects.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProjectsSectionConfigRepository extends BaseRepository<ProjectsSectionConfig, UUID> {

    Optional<ProjectsSectionConfig> findBySectionTypeAndDeletedFalse(Integer sectionType);

    boolean existsBySectionTypeAndDeletedFalse(Integer sectionType);
}
