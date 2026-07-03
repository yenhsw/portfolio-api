package com.portfolio.module.educational.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EducationalHighlightRepository extends BaseRepository<EducationalHighlight, UUID> {

    List<EducationalHighlight> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<EducationalHighlight> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<EducationalHighlight> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
