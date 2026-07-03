package com.portfolio.module.educational.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EducationalTimelineRepository extends BaseRepository<EducationalTimelineItem, UUID> {

    List<EducationalTimelineItem> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<EducationalTimelineItem> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<EducationalTimelineItem> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
