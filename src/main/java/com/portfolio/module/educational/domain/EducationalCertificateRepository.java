package com.portfolio.module.educational.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EducationalCertificateRepository extends BaseRepository<EducationalCertificate, UUID> {

    List<EducationalCertificate> findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    List<EducationalCertificate> findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(Integer sectionType);

    Optional<EducationalCertificate> findByIdAndSectionTypeAndDeletedFalse(UUID id, Integer sectionType);
}
