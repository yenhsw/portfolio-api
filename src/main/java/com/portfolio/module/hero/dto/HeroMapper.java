package com.portfolio.module.hero.dto;

import com.portfolio.module.hero.domain.HeroAvatar;
import com.portfolio.module.hero.domain.HeroButtons;
import com.portfolio.module.hero.domain.HeroSectionConfig;
import com.portfolio.module.hero.domain.HeroSocialLink;
import com.portfolio.module.hero.domain.HeroTypingLine;
import org.springframework.stereotype.Component;

@Component
public class HeroMapper {

    public HeroDto.SectionConfigResponse toSectionResponse(HeroSectionConfig entity) {
        return new HeroDto.SectionConfigResponse(
            entity.getSectionType(),
            entity.getGreeting(),
            entity.getNameText(),
            entity.getNameAccent(),
            entity.getDescription(),
            entity.getTypingPrefix()
        );
    }

    public HeroDto.AvatarResponse toAvatarResponse(HeroAvatar entity) {
        return new HeroDto.AvatarResponse(
            entity.getSectionType(),
            entity.getImageUrl(),
            entity.getAlt(),
            entity.getFallbackInitials(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public HeroDto.ButtonsResponse toButtonsResponse(HeroButtons entity) {
        return new HeroDto.ButtonsResponse(
            entity.getSectionType(),
            entity.getContactLabel(),
            entity.getContactScrollTarget(),
            entity.getContactVariant(),
            entity.getContactBorderBeam(),
            Boolean.TRUE.equals(entity.getContactEnabled()),
            entity.getCvLabel(),
            entity.getCvUrl(),
            entity.getCvVariant(),
            entity.getCvBorderBeam(),
            Boolean.TRUE.equals(entity.getCvEnabled())
        );
    }

    public HeroDto.TypingLineResponse toTypingResponse(HeroTypingLine entity) {
        return new HeroDto.TypingLineResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getText(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public HeroDto.SocialLinkResponse toSocialResponse(HeroSocialLink entity) {
        return new HeroDto.SocialLinkResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getName(),
            entity.getIcon(),
            entity.getUrl(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public void updateSection(HeroSectionConfig entity, HeroDto.SectionConfigRequest request) {
        entity.setSectionType(request.type());
        entity.setGreeting(request.greeting());
        entity.setNameText(request.nameText());
        entity.setNameAccent(request.nameAccent());
        entity.setDescription(request.description());
        entity.setTypingPrefix(request.typingPrefix());
    }

    public void updateAvatar(HeroAvatar entity, HeroDto.AvatarRequest request) {
        entity.setSectionType(request.type());
        entity.setImageUrl(request.imageUrl());
        entity.setAlt(request.alt());
        entity.setFallbackInitials(request.fallbackInitials());
        entity.setIsActive(request.isActive());
    }

    public void updateButtons(HeroButtons entity, HeroDto.ButtonsRequest request) {
        entity.setSectionType(request.type());
        entity.setContactLabel(request.contactLabel());
        entity.setContactScrollTarget(request.contactScrollTarget());
        entity.setContactVariant(request.contactVariant());
        entity.setContactBorderBeam(request.contactBorderBeam());
        entity.setContactEnabled(request.contactEnabled());
        entity.setCvLabel(request.cvLabel());
        entity.setCvUrl(request.cvUrl());
        entity.setCvVariant(request.cvVariant());
        entity.setCvBorderBeam(request.cvBorderBeam());
        entity.setCvEnabled(request.cvEnabled());
    }

    public HeroTypingLine toTypingEntity(HeroDto.TypingLineCreateRequest request) {
        HeroTypingLine entity = new HeroTypingLine();
        entity.setSectionType(request.type());
        entity.setText(request.text());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateTyping(HeroTypingLine entity, HeroDto.TypingLineUpdateRequest request) {
        entity.setSectionType(request.type());
        entity.setText(request.text());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(request.isActive());
    }

    public HeroSocialLink toSocialEntity(HeroDto.SocialLinkCreateRequest request) {
        HeroSocialLink entity = new HeroSocialLink();
        entity.setSectionType(request.type());
        entity.setName(request.name());
        entity.setIcon(request.icon());
        entity.setUrl(request.url());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateSocial(HeroSocialLink entity, HeroDto.SocialLinkUpdateRequest request) {
        entity.setSectionType(request.type());
        entity.setName(request.name());
        entity.setIcon(request.icon());
        entity.setUrl(request.url());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(request.isActive());
    }
}
