package com.portfolio.module.educational.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EducationalFutureGoalRepository extends BaseRepository<EducationalFutureGoal, UUID> {

    List<EducationalFutureGoal> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<EducationalFutureGoal> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<EducationalFutureGoal> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
