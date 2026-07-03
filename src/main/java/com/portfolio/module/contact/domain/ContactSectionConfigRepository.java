package com.portfolio.module.contact.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface ContactSectionConfigRepository extends BaseRepository<ContactSectionConfig, UUID> {

    Optional<ContactSectionConfig> findBySectionTypeAndDeletedFalse(Integer sectionType);

    boolean existsBySectionTypeAndDeletedFalse(Integer sectionType);
}
