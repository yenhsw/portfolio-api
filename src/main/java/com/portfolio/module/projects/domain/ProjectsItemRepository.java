package com.portfolio.module.projects.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectsItemRepository extends BaseRepository<ProjectsItem, UUID> {

    List<ProjectsItem> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<ProjectsItem> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<ProjectsItem> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
