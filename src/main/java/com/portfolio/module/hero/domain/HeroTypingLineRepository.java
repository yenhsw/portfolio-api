package com.portfolio.module.hero.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HeroTypingLineRepository extends BaseRepository<HeroTypingLine, UUID> {

    List<HeroTypingLine> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<HeroTypingLine> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<HeroTypingLine> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
