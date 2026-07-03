package com.portfolio.module.hero.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HeroSocialLinkRepository extends BaseRepository<HeroSocialLink, UUID> {

    List<HeroSocialLink> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<HeroSocialLink> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<HeroSocialLink> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
