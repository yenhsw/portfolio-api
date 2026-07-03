package com.portfolio.module.contact.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContactSocialItemRepository extends BaseRepository<ContactSocialItem, UUID> {

    List<ContactSocialItem> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<ContactSocialItem> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<ContactSocialItem> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
