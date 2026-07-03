package com.portfolio.module.contact.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ContactMailSendConfigRepository extends JpaRepository<ContactMailSendConfig, UUID> {

    Optional<ContactMailSendConfig> findFirstByDeletedFalse();
}
