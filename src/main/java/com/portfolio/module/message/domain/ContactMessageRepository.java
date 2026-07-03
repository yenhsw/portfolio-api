package com.portfolio.module.message.domain;

import com.portfolio.infrastructure.database.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContactMessageRepository extends BaseRepository<ContactMessage, UUID> {

    List<ContactMessage> findByDeletedFalseOrderByCreatedAtDesc();

    List<ContactMessage> findByFolderAndDeletedFalseOrderByCreatedAtDesc(String folder);

    List<ContactMessage> findByIsReadFalseAndFolderAndDeletedFalseOrderByCreatedAtDesc(String folder);

    List<ContactMessage> findByIsStarredTrueAndDeletedFalseOrderByCreatedAtDesc();

    Optional<ContactMessage> findByIdAndDeletedFalse(UUID id);
}
