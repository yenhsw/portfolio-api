package com.portfolio.module.skills.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SkillsCategoryRepository extends BaseRepository<SkillsCategory, UUID> {

    List<SkillsCategory> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<SkillsCategory> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<SkillsCategory> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);

    boolean existsBySectionTypeAndNameIgnoreCaseAndDeletedFalse(Integer sectionType, String name);

    boolean existsBySectionTypeAndNameIgnoreCaseAndDeletedFalseAndIdNot(
        Integer sectionType, String name, UUID id);
}
