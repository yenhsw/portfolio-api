package com.portfolio.module.message;

import com.portfolio.infrastructure.mail.ContactMailService;
import com.portfolio.infrastructure.security.ContactRateLimiter;
import com.portfolio.module.contact.ContactTypeValidator;
import com.portfolio.module.contact.domain.ContactFormSettings;
import com.portfolio.module.contact.domain.ContactFormSettingsRepository;
import com.portfolio.module.message.domain.ContactMessage;
import com.portfolio.module.message.domain.ContactMessageRepository;
import com.portfolio.module.message.dto.MessageDto;
import com.portfolio.module.message.dto.MessageMapper;
import com.portfolio.shared.base.AuditorContext;
import com.portfolio.shared.exception.BusinessException;
import com.portfolio.shared.exception.ResourceNotFoundException;
import com.portfolio.shared.logging.MdcUtils;
import com.portfolio.shared.response.ApiError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class MessageService {

    private final ContactMessageRepository messageRepository;
    private final ContactFormSettingsRepository formSettingsRepository;
    private final ContactRateLimiter rateLimiter;
    private final ContactMailService mailService;
    private final MessageMapper mapper;

    /* ── Public submit ──────────────────────────────────── */

    @Transactional
    public MessageDto.SubmitResponse submitContactMessage(MessageDto.SubmitRequest request, String clientIp) {
        rateLimiter.check(clientIp);
        ContactTypeValidator.validateBodyType(request.type());

        ContactFormSettings settings = formSettingsRepository
            .findBySectionTypeAndDeletedFalse(request.type())
            .orElseThrow(() -> new BusinessException(
                ApiError.OPERATION_NOT_ALLOWED, "Contact form is not configured"));

        if (!Boolean.TRUE.equals(settings.getEnabled())) {
            throw new BusinessException(ApiError.OPERATION_NOT_ALLOWED, "Contact form is currently disabled");
        }

        if (request.message().length() > settings.getMessageMaxLength()) {
            throw new BusinessException(
                ApiError.VALIDATION_FAILED,
                "Message exceeds maximum length of " + settings.getMessageMaxLength());
        }

        return withAuditor("contact-form", () -> {
            ContactMessage entity = new ContactMessage();
            entity.setSectionType(request.type());
            entity.setFullName(request.fullName());
            entity.setEmail(request.email());
            entity.setPhone(request.phone());
            entity.setSubject(request.subject());
            entity.setMessage(request.message());
            entity.setStatus("new");
            entity.setFolder("inbox");
            entity.setIsRead(false);
            entity.setPriority("medium");

            ContactMessage saved = messageRepository.save(entity);

            try {
                mailService.sendContactNotification(saved, request.type());
            } catch (Exception e) {
                log.error("Failed to send contact notification for message {}", saved.getId(), e);
            }

            return new MessageDto.SubmitResponse(saved.getId().toString(), saved.getCreatedAt());
        });
    }

    /* ── Admin inbox ────────────────────────────────────── */

    public List<MessageDto.MessageResponse> listMessages(String folder, Integer type) {
        List<ContactMessage> messages;
        if (!StringUtils.hasText(folder)) {
            messages = messageRepository.findByDeletedFalseOrderByCreatedAtDesc();
        } else {
            messages = switch (folder) {
                case "inbox" -> messageRepository.findByFolderAndDeletedFalseOrderByCreatedAtDesc("inbox");
                case "unread" -> messageRepository.findByIsReadFalseAndFolderAndDeletedFalseOrderByCreatedAtDesc("inbox");
                case "starred" -> messageRepository.findByIsStarredTrueAndDeletedFalseOrderByCreatedAtDesc();
                case "archived", "trash", "spam" ->
                    messageRepository.findByFolderAndDeletedFalseOrderByCreatedAtDesc(folder);
                default -> messageRepository.findByDeletedFalseOrderByCreatedAtDesc();
            };
        }
        if (type != null) {
            ContactTypeValidator.validateQueryType(type);
            messages = messages.stream()
                .filter(message -> type.equals(message.getSectionType()))
                .toList();
        }
        return messages.stream().map(mapper::toMessageResponse).toList();
    }

    public MessageDto.MessageResponse getMessage(UUID id) {
        return mapper.toMessageResponse(findMessage(id));
    }

    @Transactional
    public MessageDto.MessageResponse markRead(UUID id) {
        return withAuditor(() -> {
            ContactMessage entity = findMessage(id);
            entity.setIsRead(true);
            if ("new".equals(entity.getStatus())) {
                entity.setStatus("read");
            }
            return mapper.toMessageResponse(messageRepository.save(entity));
        });
    }

    @Transactional
    public MessageDto.MessageResponse markUnread(UUID id) {
        return withAuditor(() -> {
            ContactMessage entity = findMessage(id);
            entity.setIsRead(false);
            return mapper.toMessageResponse(messageRepository.save(entity));
        });
    }

    @Transactional
    public MessageDto.MessageResponse toggleStar(UUID id) {
        return withAuditor(() -> {
            ContactMessage entity = findMessage(id);
            entity.setIsStarred(!Boolean.TRUE.equals(entity.getIsStarred()));
            return mapper.toMessageResponse(messageRepository.save(entity));
        });
    }

    @Transactional
    public MessageDto.MessageResponse updateStar(UUID id, boolean isStarred) {
        return withAuditor(() -> {
            ContactMessage entity = findMessage(id);
            entity.setIsStarred(isStarred);
            return mapper.toMessageResponse(messageRepository.save(entity));
        });
    }

    @Transactional
    public MessageDto.MessageResponse archive(UUID id) {
        return withAuditor(() -> {
            ContactMessage entity = findMessage(id);
            entity.setFolder("archived");
            entity.setStatus("archived");
            return mapper.toMessageResponse(messageRepository.save(entity));
        });
    }

    @Transactional
    public MessageDto.MessageResponse restore(UUID id) {
        return withAuditor(() -> {
            ContactMessage entity = findMessage(id);
            entity.setFolder("inbox");
            entity.setStatus(Boolean.TRUE.equals(entity.getIsRead()) ? "read" : "new");
            return mapper.toMessageResponse(messageRepository.save(entity));
        });
    }

    @Transactional
    public MessageDto.MessageResponse moveToTrash(UUID id) {
        return withAuditor(() -> {
            ContactMessage entity = findMessage(id);
            entity.setFolder("trash");
            entity.setStatus("deleted");
            return mapper.toMessageResponse(messageRepository.save(entity));
        });
    }

    @Transactional
    public MessageDto.MessageResponse markSpam(UUID id) {
        return withAuditor(() -> {
            ContactMessage entity = findMessage(id);
            entity.setFolder("spam");
            entity.setStatus("spam");
            return mapper.toMessageResponse(messageRepository.save(entity));
        });
    }

    /* ── Helpers ────────────────────────────────────────── */

    private ContactMessage findMessage(UUID id) {
        return messageRepository.findByIdAndDeletedFalse(id)
            .orElseThrow(() -> new ResourceNotFoundException("ContactMessage", "id", id.toString()));
    }

    private <T> T withAuditor(Supplier<T> action) {
        String auditor = MdcUtils.get(MdcUtils.USER_ID);
        AuditorContext.setAuditor(auditor != null ? auditor : "api-user");
        try {
            return action.get();
        } finally {
            AuditorContext.clear();
        }
    }

    private <T> T withAuditor(String auditor, Supplier<T> action) {
        AuditorContext.setAuditor(auditor);
        try {
            return action.get();
        } finally {
            AuditorContext.clear();
        }
    }
}
