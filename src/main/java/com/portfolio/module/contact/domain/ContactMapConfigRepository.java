package com.portfolio.module.contact.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface ContactMapConfigRepository extends BaseRepository<ContactMapConfig, UUID> {

    Optional<ContactMapConfig> findBySectionTypeAndDeletedFalse(Integer sectionType);

    boolean existsBySectionTypeAndDeletedFalse(Integer sectionType);
}
