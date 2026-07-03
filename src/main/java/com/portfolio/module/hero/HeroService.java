package com.portfolio.module.hero;

import com.portfolio.module.hero.domain.HeroAvatar;
import com.portfolio.module.hero.domain.HeroAvatarRepository;
import com.portfolio.module.hero.domain.HeroButtons;
import com.portfolio.module.hero.domain.HeroButtonsRepository;
import com.portfolio.module.hero.domain.HeroSectionConfig;
import com.portfolio.module.hero.domain.HeroSectionConfigRepository;
import com.portfolio.module.hero.domain.HeroSocialLink;
import com.portfolio.module.hero.domain.HeroSocialLinkRepository;
import com.portfolio.module.hero.domain.HeroTypingLine;
import com.portfolio.module.hero.domain.HeroTypingLineRepository;
import com.portfolio.module.hero.dto.HeroDto;
import com.portfolio.module.hero.dto.HeroMapper;
import com.portfolio.shared.base.AuditorContext;
import com.portfolio.shared.exception.ResourceNotFoundException;
import com.portfolio.shared.logging.MdcUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HeroService {

    private final HeroSectionConfigRepository sectionRepository;
    private final HeroAvatarRepository avatarRepository;
    private final HeroButtonsRepository buttonsRepository;
    private final HeroTypingLineRepository typingRepository;
    private final HeroSocialLinkRepository socialRepository;
    private final HeroMapper mapper;

    /* ── Public ─────────────────────────────────────────── */

    public HeroDto.PublicAggregateResponse getPublicAggregate(Integer type) {
        HeroTypeValidator.validateQueryType(type);
        return new HeroDto.PublicAggregateResponse(
            HeroConstants.SECTION_TYPE,
            getSection(type),
            getAvatar(type),
            getButtons(type),
            typingRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toTypingResponse).toList(),
            socialRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toSocialResponse).toList()
        );
    }

    /* ── Section config ─────────────────────────────────── */

    public HeroDto.SectionConfigResponse getSection(Integer type) {
        HeroTypeValidator.validateQueryType(type);
        return mapper.toSectionResponse(findSection(type));
    }

    @Transactional
    public HeroDto.SectionConfigResponse upsertSection(HeroDto.SectionConfigRequest request) {
        HeroTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            HeroSectionConfig entity = sectionRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(HeroSectionConfig::new);
            mapper.updateSection(entity, request);
            return mapper.toSectionResponse(sectionRepository.save(entity));
        });
    }

    /* ── Avatar ─────────────────────────────────────────── */

    public HeroDto.AvatarResponse getAvatar(Integer type) {
        HeroTypeValidator.validateQueryType(type);
        return mapper.toAvatarResponse(findAvatar(type));
    }

    @Transactional
    public HeroDto.AvatarResponse upsertAvatar(HeroDto.AvatarRequest request) {
        HeroTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            HeroAvatar entity = avatarRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(HeroAvatar::new);
            mapper.updateAvatar(entity, request);
            return mapper.toAvatarResponse(avatarRepository.save(entity));
        });
    }

    /* ── Buttons ────────────────────────────────────────── */

    public HeroDto.ButtonsResponse getButtons(Integer type) {
        HeroTypeValidator.validateQueryType(type);
        return mapper.toButtonsResponse(findButtons(type));
    }

    @Transactional
    public HeroDto.ButtonsResponse upsertButtons(HeroDto.ButtonsRequest request) {
        HeroTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            HeroButtons entity = buttonsRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(HeroButtons::new);
            mapper.updateButtons(entity, request);
            return mapper.toButtonsResponse(buttonsRepository.save(entity));
        });
    }

    /* ── Typing lines ───────────────────────────────────── */

    public List<HeroDto.TypingLineResponse> listTypingLines(Integer type) {
        HeroTypeValidator.validateQueryType(type);
        return typingRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toTypingResponse).toList();
    }

    @Transactional
    public HeroDto.TypingLineResponse createTypingLine(HeroDto.TypingLineCreateRequest request) {
        HeroTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> mapper.toTypingResponse(
            typingRepository.save(mapper.toTypingEntity(request))));
    }

    @Transactional
    public HeroDto.TypingLineResponse updateTypingLine(UUID id, HeroDto.TypingLineUpdateRequest request) {
        HeroTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            HeroTypingLine entity = findTypingLine(id, request.type());
            mapper.updateTyping(entity, request);
            return mapper.toTypingResponse(typingRepository.save(entity));
        });
    }

    @Transactional
    public void deleteTypingLine(UUID id, Integer type) {
        HeroTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            HeroTypingLine entity = findTypingLine(id, type);
            entity.markDeleted();
            typingRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public HeroDto.TypingLineResponse patchTypingLineStatus(UUID id, HeroDto.StatusRequest request) {
        HeroTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            HeroTypingLine entity = findTypingLine(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toTypingResponse(typingRepository.save(entity));
        });
    }

    /* ── Social links ───────────────────────────────────── */

    public List<HeroDto.SocialLinkResponse> listSocialLinks(Integer type) {
        HeroTypeValidator.validateQueryType(type);
        return socialRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toSocialResponse).toList();
    }

    @Transactional
    public HeroDto.SocialLinkResponse createSocialLink(HeroDto.SocialLinkCreateRequest request) {
        HeroTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> mapper.toSocialResponse(
            socialRepository.save(mapper.toSocialEntity(request))));
    }

    @Transactional
    public HeroDto.SocialLinkResponse updateSocialLink(UUID id, HeroDto.SocialLinkUpdateRequest request) {
        HeroTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            HeroSocialLink entity = findSocialLink(id, request.type());
            mapper.updateSocial(entity, request);
            return mapper.toSocialResponse(socialRepository.save(entity));
        });
    }

    @Transactional
    public void deleteSocialLink(UUID id, Integer type) {
        HeroTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            HeroSocialLink entity = findSocialLink(id, type);
            entity.markDeleted();
            socialRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public HeroDto.SocialLinkResponse patchSocialLinkStatus(UUID id, HeroDto.StatusRequest request) {
        HeroTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            HeroSocialLink entity = findSocialLink(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toSocialResponse(socialRepository.save(entity));
        });
    }

    /* ── Helpers ────────────────────────────────────────── */

    private HeroSectionConfig findSection(Integer type) {
        return sectionRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("HeroSectionConfig", "type", type.toString()));
    }

    private HeroAvatar findAvatar(Integer type) {
        return avatarRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("HeroAvatar", "type", type.toString()));
    }

    private HeroButtons findButtons(Integer type) {
        return buttonsRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("HeroButtons", "type", type.toString()));
    }

    private HeroTypingLine findTypingLine(UUID id, Integer type) {
        return typingRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("HeroTypingLine", "id", id.toString()));
    }

    private HeroSocialLink findSocialLink(UUID id, Integer type) {
        return socialRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("HeroSocialLink", "id", id.toString()));
    }

    private <T> T withAuditor(java.util.function.Supplier<T> action) {
        String auditor = MdcUtils.get(MdcUtils.USER_ID);
        AuditorContext.setAuditor(auditor != null ? auditor : "api-user");
        try {
            return action.get();
        } finally {
            AuditorContext.clear();
        }
    }
}
