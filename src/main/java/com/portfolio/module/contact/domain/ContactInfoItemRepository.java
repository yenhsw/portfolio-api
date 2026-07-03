package com.portfolio.module.contact.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContactInfoItemRepository extends BaseRepository<ContactInfoItem, UUID> {

    List<ContactInfoItem> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<ContactInfoItem> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<ContactInfoItem> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
