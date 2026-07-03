package com.portfolio.module.projects.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectsFilterRepository extends BaseRepository<ProjectsFilter, UUID> {

    List<ProjectsFilter> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<ProjectsFilter> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<ProjectsFilter> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);

    boolean existsBySectionTypeAndFilterKeyIgnoreCaseAndDeletedFalse(Integer sectionType, String filterKey);

    boolean existsBySectionTypeAndFilterKeyIgnoreCaseAndDeletedFalseAndIdNot(
        Integer sectionType, String filterKey, UUID id);
}
