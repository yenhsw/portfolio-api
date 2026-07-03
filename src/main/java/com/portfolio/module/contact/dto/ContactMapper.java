package com.portfolio.module.contact.dto;

import com.portfolio.module.contact.domain.ContactCtaConfig;
import com.portfolio.module.contact.domain.ContactFormSettings;
import com.portfolio.module.contact.domain.ContactInfoItem;
import com.portfolio.module.contact.domain.ContactMailReceiveConfig;
import com.portfolio.module.contact.domain.ContactMailSendConfig;
import com.portfolio.module.contact.domain.ContactMapConfig;
import com.portfolio.module.contact.domain.ContactSectionConfig;
import com.portfolio.module.contact.domain.ContactSocialItem;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ContactMapper {

    public ContactDto.SectionConfigResponse toSectionResponse(ContactSectionConfig entity) {
        return new ContactDto.SectionConfigResponse(
            entity.getSectionType(),
            entity.getSectionTag(),
            entity.getTitleAccent(),
            entity.getTitleText(),
            entity.getSubtitle(),
            entity.getInfoTitle(),
            entity.getFormTitle(),
            entity.getSocialTitle()
        );
    }

    public ContactDto.InfoResponse toInfoResponse(ContactInfoItem entity) {
        return new ContactDto.InfoResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getLabel(),
            entity.getValue(),
            entity.getLink(),
            entity.getIconSvg(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public ContactDto.InfoPublicResponse toInfoPublicResponse(ContactInfoItem entity) {
        return new ContactDto.InfoPublicResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getLabel(),
            entity.getValue(),
            entity.getLink(),
            entity.getIconSvg(),
            entity.getSortOrder()
        );
    }

    public ContactDto.SocialResponse toSocialResponse(ContactSocialItem entity) {
        return new ContactDto.SocialResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getName(),
            entity.getUrl(),
            entity.getColor(),
            entity.getIconSvg(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public ContactDto.SocialPublicResponse toSocialPublicResponse(ContactSocialItem entity) {
        return new ContactDto.SocialPublicResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getName(),
            entity.getUrl(),
            entity.getColor(),
            entity.getIconSvg(),
            entity.getSortOrder()
        );
    }

    public ContactDto.MapResponse toMapResponse(ContactMapConfig entity) {
        return new ContactDto.MapResponse(
            entity.getSectionType(),
            entity.getIcon(),
            entity.getText(),
            entity.getGoogleMapUrl(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public ContactDto.CtaResponse toCtaResponse(ContactCtaConfig entity) {
        return new ContactDto.CtaResponse(
            entity.getSectionType(),
            entity.getTitle(),
            entity.getDescription(),
            entity.getPrimaryLabel(),
            entity.getPrimaryLink(),
            entity.getSecondaryLabel(),
            entity.getSecondaryLink(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public ContactDto.FormResponse toFormResponse(ContactFormSettings entity) {
        return new ContactDto.FormResponse(
            entity.getSectionType(),
            Boolean.TRUE.equals(entity.getEnabled()),
            entity.getMessageMaxLength(),
            entity.getSuccessMessage()
        );
    }

    public ContactDto.FormPublicResponse toFormPublicResponse(ContactFormSettings entity) {
        return new ContactDto.FormPublicResponse(
            entity.getSectionType(),
            Boolean.TRUE.equals(entity.getEnabled()),
            entity.getMessageMaxLength(),
            entity.getSuccessMessage()
        );
    }

    public void updateSection(ContactSectionConfig entity, ContactDto.SectionConfigRequest request) {
        entity.setSectionType(request.type());
        entity.setSectionTag(request.sectionTag());
        entity.setTitleAccent(request.titleAccent());
        entity.setTitleText(request.titleText());
        entity.setSubtitle(request.subtitle());
        entity.setInfoTitle(request.infoTitle());
        entity.setFormTitle(request.formTitle());
        entity.setSocialTitle(request.socialTitle());
    }

    public ContactInfoItem toInfoEntity(ContactDto.InfoCreateRequest request) {
        ContactInfoItem entity = new ContactInfoItem();
        entity.setSectionType(request.type());
        entity.setLabel(request.label());
        entity.setValue(request.value());
        entity.setLink(request.link());
        entity.setIconSvg(request.iconSvg());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateInfo(ContactInfoItem entity, ContactDto.InfoUpdateRequest request) {
        entity.setSectionType(request.type());
        entity.setLabel(request.label());
        entity.setValue(request.value());
        entity.setLink(request.link());
        entity.setIconSvg(request.iconSvg());
        entity.setSortOrder(request.sortOrder());
    }

    public ContactSocialItem toSocialEntity(ContactDto.SocialCreateRequest request) {
        ContactSocialItem entity = new ContactSocialItem();
        entity.setSectionType(request.type());
        entity.setName(request.name());
        entity.setUrl(request.url());
        entity.setColor(request.color());
        entity.setIconSvg(request.iconSvg());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateSocial(ContactSocialItem entity, ContactDto.SocialUpdateRequest request) {
        entity.setSectionType(request.type());
        entity.setName(request.name());
        entity.setUrl(request.url());
        entity.setColor(request.color());
        entity.setIconSvg(request.iconSvg());
        entity.setSortOrder(request.sortOrder());
    }

    public void updateMap(ContactMapConfig entity, ContactDto.MapRequest request) {
        entity.setSectionType(request.type());
        entity.setIcon(request.icon());
        entity.setText(request.text());
        entity.setGoogleMapUrl(request.googleMapUrl());
        entity.setIsActive(request.isActive());
    }

    public void updateCta(ContactCtaConfig entity, ContactDto.CtaRequest request) {
        entity.setSectionType(request.type());
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setPrimaryLabel(request.primaryLabel());
        entity.setPrimaryLink(request.primaryLink());
        entity.setSecondaryLabel(request.secondaryLabel());
        entity.setSecondaryLink(request.secondaryLink());
        entity.setIsActive(request.isActive());
    }

    public void updateForm(ContactFormSettings entity, ContactDto.FormRequest request) {
        entity.setSectionType(request.type());
        entity.setEnabled(request.enabled());
        entity.setMessageMaxLength(request.messageMaxLength());
        entity.setSuccessMessage(request.successMessage());
    }

    public ContactDto.MailSendConfigResponse toMailSendConfigResponse(ContactMailSendConfig entity) {
        return new ContactDto.MailSendConfigResponse(
            Boolean.TRUE.equals(entity.getEnabled()),
            entity.getSmtpHost(),
            entity.getSmtpPort(),
            entity.getSmtpUsername(),
            StringUtils.hasText(entity.getSmtpPassword()),
            entity.getFromEmail(),
            entity.getSubjectPrefix(),
            entity.getDefaultEncoding(),
            Boolean.TRUE.equals(entity.getSmtpAuth()),
            Boolean.TRUE.equals(entity.getStartTlsEnable())
        );
    }

    public void updateMailSendConfig(ContactMailSendConfig entity, ContactDto.MailSendConfigRequest request) {
        entity.setEnabled(request.enabled());
        entity.setSmtpHost(request.smtpHost());
        entity.setSmtpPort(request.smtpPort());
        entity.setSmtpUsername(request.smtpUsername());
        entity.setFromEmail(request.fromEmail());
        entity.setSubjectPrefix(request.subjectPrefix());
        entity.setDefaultEncoding(request.defaultEncoding());
        entity.setSmtpAuth(request.smtpAuth());
        entity.setStartTlsEnable(request.startTlsEnable());
    }

    public ContactDto.MailReceiveConfigResponse toMailReceiveConfigResponse(ContactMailReceiveConfig entity) {
        return new ContactDto.MailReceiveConfigResponse(
            entity.getSectionType(),
            entity.getNotificationEmail()
        );
    }

    public void updateMailReceiveConfig(ContactMailReceiveConfig entity, ContactDto.MailReceiveConfigRequest request) {
        entity.setSectionType(request.type());
        entity.setNotificationEmail(request.notificationEmail());
    }
}
