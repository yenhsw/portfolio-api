package com.portfolio.module.skills.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface SkillsSectionConfigRepository extends BaseRepository<SkillsSectionConfig, UUID> {

    Optional<SkillsSectionConfig> findBySectionTypeAndDeletedFalse(Integer sectionType);

    boolean existsBySectionTypeAndDeletedFalse(Integer sectionType);
}
