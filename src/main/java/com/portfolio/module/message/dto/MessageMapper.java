package com.portfolio.module.message.dto;

import com.portfolio.module.message.domain.ContactMessage;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MessageMapper {

    public MessageDto.MessageResponse toMessageResponse(ContactMessage entity) {
        return new MessageDto.MessageResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getFullName(),
            entity.getEmail(),
            entity.getPhone(),
            entity.getSubject(),
            entity.getMessage(),
            entity.getPriority(),
            entity.getStatus(),
            Boolean.TRUE.equals(entity.getIsStarred()),
            Boolean.TRUE.equals(entity.getIsRead()),
            entity.getFolder(),
            List.of(),
            List.of(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}
