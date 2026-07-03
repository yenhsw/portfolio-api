package com.portfolio.module.contact;

import com.portfolio.module.contact.domain.ContactCtaConfig;
import com.portfolio.module.contact.domain.ContactCtaConfigRepository;
import com.portfolio.module.contact.domain.ContactFormSettings;
import com.portfolio.module.contact.domain.ContactFormSettingsRepository;
import com.portfolio.module.contact.domain.ContactInfoItem;
import com.portfolio.module.contact.domain.ContactInfoItemRepository;
import com.portfolio.module.contact.domain.ContactMapConfig;
import com.portfolio.module.contact.domain.ContactMapConfigRepository;
import com.portfolio.module.contact.domain.ContactSectionConfig;
import com.portfolio.module.contact.domain.ContactSectionConfigRepository;
import com.portfolio.module.contact.domain.ContactSocialItem;
import com.portfolio.module.contact.domain.ContactSocialItemRepository;
import com.portfolio.module.contact.dto.ContactDto;
import com.portfolio.module.contact.dto.ContactMapper;
import com.portfolio.shared.base.AuditorContext;
import com.portfolio.shared.exception.ResourceNotFoundException;
import com.portfolio.shared.logging.MdcUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactService {

    private final ContactSectionConfigRepository sectionRepository;
    private final ContactInfoItemRepository infoRepository;
    private final ContactSocialItemRepository socialRepository;
    private final ContactMapConfigRepository mapRepository;
    private final ContactCtaConfigRepository ctaRepository;
    private final ContactFormSettingsRepository formRepository;
    private final ContactMapper mapper;

    public ContactDto.PublicAggregateResponse getPublicAggregate(Integer type) {
        ContactTypeValidator.validateQueryType(type);
        return new ContactDto.PublicAggregateResponse(
            ContactConstants.SECTION_TYPE,
            getSection(type),
            infoRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toInfoPublicResponse).toList(),
            socialRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toSocialPublicResponse).toList(),
            getMap(type),
            getCta(type),
            getFormPublic(type)
        );
    }

    private ContactDto.FormPublicResponse getFormPublic(Integer type) {
        ContactTypeValidator.validateQueryType(type);
        return mapper.toFormPublicResponse(findForm(type));
    }

    public ContactDto.SectionConfigResponse getSection(Integer type) {
        ContactTypeValidator.validateQueryType(type);
        return mapper.toSectionResponse(findSection(type));
    }

    @Transactional
    public ContactDto.SectionConfigResponse upsertSection(ContactDto.SectionConfigRequest request) {
        ContactTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ContactSectionConfig entity = sectionRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(ContactSectionConfig::new);
            mapper.updateSection(entity, request);
            return mapper.toSectionResponse(sectionRepository.save(entity));
        });
    }

    public List<ContactDto.InfoResponse> listInfo(Integer type) {
        ContactTypeValidator.validateQueryType(type);
        return infoRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toInfoResponse).toList();
    }

    @Transactional
    public ContactDto.InfoResponse createInfo(ContactDto.InfoCreateRequest request) {
        ContactTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> mapper.toInfoResponse(
            infoRepository.save(mapper.toInfoEntity(request))));
    }

    @Transactional
    public ContactDto.InfoResponse updateInfo(UUID id, ContactDto.InfoUpdateRequest request) {
        ContactTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ContactInfoItem entity = findInfo(id, request.type());
            mapper.updateInfo(entity, request);
            return mapper.toInfoResponse(infoRepository.save(entity));
        });
    }

    @Transactional
    public void deleteInfo(UUID id, Integer type) {
        ContactTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            ContactInfoItem entity = findInfo(id, type);
            entity.markDeleted();
            infoRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public ContactDto.InfoResponse patchInfoStatus(UUID id, ContactDto.StatusRequest request) {
        ContactTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ContactInfoItem entity = findInfo(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toInfoResponse(infoRepository.save(entity));
        });
    }

    public List<ContactDto.SocialResponse> listSocial(Integer type) {
        ContactTypeValidator.validateQueryType(type);
        return socialRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toSocialResponse).toList();
    }

    @Transactional
    public ContactDto.SocialResponse createSocial(ContactDto.SocialCreateRequest request) {
        ContactTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> mapper.toSocialResponse(
            socialRepository.save(mapper.toSocialEntity(request))));
    }

    @Transactional
    public ContactDto.SocialResponse updateSocial(UUID id, ContactDto.SocialUpdateRequest request) {
        ContactTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ContactSocialItem entity = findSocial(id, request.type());
            mapper.updateSocial(entity, request);
            return mapper.toSocialResponse(socialRepository.save(entity));
        });
    }

    @Transactional
    public void deleteSocial(UUID id, Integer type) {
        ContactTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            ContactSocialItem entity = findSocial(id, type);
            entity.markDeleted();
            socialRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public ContactDto.SocialResponse patchSocialStatus(UUID id, ContactDto.StatusRequest request) {
        ContactTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ContactSocialItem entity = findSocial(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toSocialResponse(socialRepository.save(entity));
        });
    }

    public ContactDto.MapResponse getMap(Integer type) {
        ContactTypeValidator.validateQueryType(type);
        return mapper.toMapResponse(findMap(type));
    }

    @Transactional
    public ContactDto.MapResponse upsertMap(ContactDto.MapRequest request) {
        ContactTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ContactMapConfig entity = mapRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(ContactMapConfig::new);
            mapper.updateMap(entity, request);
            return mapper.toMapResponse(mapRepository.save(entity));
        });
    }

    public ContactDto.CtaResponse getCta(Integer type) {
        ContactTypeValidator.validateQueryType(type);
        return mapper.toCtaResponse(findCta(type));
    }

    @Transactional
    public ContactDto.CtaResponse upsertCta(ContactDto.CtaRequest request) {
        ContactTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ContactCtaConfig entity = ctaRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(ContactCtaConfig::new);
            mapper.updateCta(entity, request);
            return mapper.toCtaResponse(ctaRepository.save(entity));
        });
    }

    public ContactDto.FormResponse getForm(Integer type) {
        ContactTypeValidator.validateQueryType(type);
        return mapper.toFormResponse(findForm(type));
    }

    @Transactional
    public ContactDto.FormResponse upsertForm(ContactDto.FormRequest request) {
        ContactTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ContactFormSettings entity = formRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(ContactFormSettings::new);
            mapper.updateForm(entity, request);
            return mapper.toFormResponse(formRepository.save(entity));
        });
    }

    private ContactSectionConfig findSection(Integer type) {
        return sectionRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("ContactSectionConfig", "type", type.toString()));
    }

    private ContactInfoItem findInfo(UUID id, Integer type) {
        return infoRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("ContactInfoItem", "id", id.toString()));
    }

    private ContactSocialItem findSocial(UUID id, Integer type) {
        return socialRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("ContactSocialItem", "id", id.toString()));
    }

    private ContactMapConfig findMap(Integer type) {
        return mapRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("ContactMapConfig", "type", type.toString()));
    }

    private ContactCtaConfig findCta(Integer type) {
        return ctaRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("ContactCtaConfig", "type", type.toString()));
    }

    private ContactFormSettings findForm(Integer type) {
        return formRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("ContactFormSettings", "type", type.toString()));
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
