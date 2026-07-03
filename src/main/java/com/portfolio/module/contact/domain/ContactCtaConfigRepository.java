package com.portfolio.module.contact.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.Optional;
import java.util.UUID;

public interface ContactCtaConfigRepository extends BaseRepository<ContactCtaConfig, UUID> {

    Optional<ContactCtaConfig> findBySectionTypeAndDeletedFalse(Integer sectionType);

    boolean existsBySectionTypeAndDeletedFalse(Integer sectionType);
}
