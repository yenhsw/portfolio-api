package com.portfolio.module.skills.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SkillsStatisticRepository extends BaseRepository<SkillsStatistic, UUID> {

    List<SkillsStatistic> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<SkillsStatistic> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<SkillsStatistic> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
