package com.portfolio.module.experience.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExperienceWorkItemRepository extends BaseRepository<ExperienceWorkItem, UUID> {

    List<ExperienceWorkItem> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<ExperienceWorkItem> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<ExperienceWorkItem> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
