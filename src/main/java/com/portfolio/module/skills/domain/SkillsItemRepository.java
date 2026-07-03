package com.portfolio.module.skills.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SkillsItemRepository extends BaseRepository<SkillsItem, UUID> {

    List<SkillsItem> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<SkillsItem> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<SkillsItem> findByCategoryIdAndDeletedFalseOrderBySortOrderAsc(UUID categoryId);

    List<SkillsItem> findByCategoryIdAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(UUID categoryId);

    Optional<SkillsItem> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
