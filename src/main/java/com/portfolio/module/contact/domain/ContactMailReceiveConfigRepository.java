package com.portfolio.module.contact.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ContactMailReceiveConfigRepository extends JpaRepository<ContactMailReceiveConfig, UUID> {

    Optional<ContactMailReceiveConfig> findBySectionTypeAndDeletedFalse(Integer sectionType);
}
