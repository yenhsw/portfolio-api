package com.portfolio.module.contact;

import com.portfolio.module.contact.domain.ContactMailReceiveConfig;
import com.portfolio.module.contact.domain.ContactMailReceiveConfigRepository;
import com.portfolio.module.contact.domain.ContactMailSendConfig;
import com.portfolio.module.contact.domain.ContactMailSendConfigRepository;
import com.portfolio.module.contact.dto.ContactDto;
import com.portfolio.module.contact.dto.ContactMapper;
import com.portfolio.shared.base.AuditorContext;
import com.portfolio.shared.exception.BusinessException;
import com.portfolio.shared.exception.ResourceNotFoundException;
import com.portfolio.shared.logging.MdcUtils;
import com.portfolio.shared.response.ApiError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactMailConfigService {

    private final ContactMailSendConfigRepository sendConfigRepository;
    private final ContactMailReceiveConfigRepository receiveConfigRepository;
    private final ContactMapper mapper;

    public ContactDto.MailSendConfigResponse getMailSendConfig() {
        return mapper.toMailSendConfigResponse(findMailSendConfig());
    }

    @Transactional
    public ContactDto.MailSendConfigResponse upsertMailSendConfig(ContactDto.MailSendConfigRequest request) {
        return withAuditor(() -> {
            ContactMailSendConfig entity = sendConfigRepository.findFirstByDeletedFalse()
                .orElseGet(ContactMailSendConfig::new);

            mapper.updateMailSendConfig(entity, request);
            if (StringUtils.hasText(request.smtpPassword())) {
                entity.setSmtpPassword(request.smtpPassword());
            } else if (entity.getId() == null) {
                throw new BusinessException(ApiError.VALIDATION_FAILED, "smtpPassword is required when creating mail send config");
            }

            return mapper.toMailSendConfigResponse(sendConfigRepository.save(entity));
        });
    }

    public ContactDto.MailReceiveConfigResponse getMailReceiveConfig(Integer type) {
        ContactTypeValidator.validateQueryType(type);
        return mapper.toMailReceiveConfigResponse(findMailReceiveConfig(type));
    }

    @Transactional
    public ContactDto.MailReceiveConfigResponse upsertMailReceiveConfig(ContactDto.MailReceiveConfigRequest request) {
        ContactTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ContactMailReceiveConfig entity = receiveConfigRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(ContactMailReceiveConfig::new);

            mapper.updateMailReceiveConfig(entity, request);
            return mapper.toMailReceiveConfigResponse(receiveConfigRepository.save(entity));
        });
    }

    private ContactMailSendConfig findMailSendConfig() {
        return sendConfigRepository.findFirstByDeletedFalse()
            .orElseThrow(() -> new ResourceNotFoundException("ContactMailSendConfig", "id", "singleton"));
    }

    private ContactMailReceiveConfig findMailReceiveConfig(Integer type) {
        return receiveConfigRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("ContactMailReceiveConfig", "type", type.toString()));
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
}
