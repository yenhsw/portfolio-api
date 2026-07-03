package com.portfolio.module.educational.dto;

import com.portfolio.module.educational.domain.EducationalCertificate;
import com.portfolio.module.educational.domain.EducationalFutureGoal;
import com.portfolio.module.educational.domain.EducationalHighlight;
import com.portfolio.module.educational.domain.EducationalSectionConfig;
import com.portfolio.module.educational.domain.EducationalTimelineItem;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class EducationalMapper {

    public EducationalDto.SectionConfigResponse toSectionResponse(EducationalSectionConfig entity) {
        return new EducationalDto.SectionConfigResponse(
            entity.getSectionType(),
            entity.getSectionTag(),
            entity.getTitleAccent(),
            entity.getTitleText(),
            entity.getSubtitle(),
            entity.getCertificatesDividerText(),
            entity.getCertificatesSubTitle(),
            entity.getFutureGoalsDividerText(),
            entity.getFutureGoalsSubTitle()
        );
    }

    public EducationalDto.HighlightResponse toHighlightResponse(EducationalHighlight entity) {
        return new EducationalDto.HighlightResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getIcon(),
            entity.getValueNumber(),
            entity.getValueSuffix(),
            entity.getLabel(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public EducationalDto.TimelineResponse toTimelineResponse(EducationalTimelineItem entity) {
        return new EducationalDto.TimelineResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getIcon(),
            entity.getInstitutionName(),
            entity.getCourseName(),
            entity.getYear(),
            entity.getDescription(),
            entity.getTechnologies() != null ? List.copyOf(entity.getTechnologies()) : List.of(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public EducationalDto.CertificateResponse toCertificateResponse(EducationalCertificate entity) {
        return new EducationalDto.CertificateResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getIcon(),
            entity.getName(),
            entity.getProvider(),
            entity.getYear(),
            entity.getBadge(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public EducationalDto.FutureGoalResponse toFutureGoalResponse(EducationalFutureGoal entity) {
        return new EducationalDto.FutureGoalResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getIcon(),
            entity.getTitle(),
            entity.getDescription(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public void updateSection(EducationalSectionConfig entity, EducationalDto.SectionConfigRequest request) {
        entity.setSectionType(request.type());
        entity.setSectionTag(request.sectionTag());
        entity.setTitleAccent(request.titleAccent());
        entity.setTitleText(request.titleText());
        entity.setSubtitle(request.subtitle());
        entity.setCertificatesDividerText(request.certificatesDividerText());
        entity.setCertificatesSubTitle(request.certificatesSubTitle());
        entity.setFutureGoalsDividerText(request.futureGoalsDividerText());
        entity.setFutureGoalsSubTitle(request.futureGoalsSubTitle());
    }

    public EducationalHighlight toHighlightEntity(EducationalDto.HighlightCreateRequest request) {
        EducationalHighlight entity = new EducationalHighlight();
        entity.setSectionType(request.type());
        entity.setIcon(request.icon());
        entity.setValueNumber(request.valueNumber());
        entity.setValueSuffix(request.valueSuffix());
        entity.setLabel(request.label());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateHighlight(EducationalHighlight entity, EducationalDto.HighlightUpdateRequest request) {
        entity.setSectionType(request.type());
        entity.setIcon(request.icon());
        entity.setValueNumber(request.valueNumber());
        entity.setValueSuffix(request.valueSuffix());
        entity.setLabel(request.label());
        entity.setSortOrder(request.sortOrder());
    }

    public EducationalTimelineItem toTimelineEntity(EducationalDto.TimelineCreateRequest request) {
        EducationalTimelineItem entity = new EducationalTimelineItem();
        entity.setSectionType(request.type());
        entity.setIcon(request.icon());
        entity.setInstitutionName(request.institutionName());
        entity.setCourseName(request.courseName());
        entity.setYear(request.year());
        entity.setDescription(request.description());
        entity.setTechnologies(new ArrayList<>(request.technologies()));
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateTimeline(EducationalTimelineItem entity, EducationalDto.TimelineUpdateRequest request) {
        entity.setSectionType(request.type());
        entity.setIcon(request.icon());
        entity.setInstitutionName(request.institutionName());
        entity.setCourseName(request.courseName());
        entity.setYear(request.year());
        entity.setDescription(request.description());
        entity.setTechnologies(new ArrayList<>(request.technologies()));
        entity.setSortOrder(request.sortOrder());
    }

    public EducationalCertificate toCertificateEntity(EducationalDto.CertificateCreateRequest request) {
        EducationalCertificate entity = new EducationalCertificate();
        entity.setSectionType(request.type());
        entity.setIcon(request.icon());
        entity.setName(request.name());
        entity.setProvider(request.provider());
        entity.setYear(request.year());
        entity.setBadge(request.badge());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateCertificate(EducationalCertificate entity, EducationalDto.CertificateUpdateRequest request) {
        entity.setSectionType(request.type());
        entity.setIcon(request.icon());
        entity.setName(request.name());
        entity.setProvider(request.provider());
        entity.setYear(request.year());
        entity.setBadge(request.badge());
        entity.setSortOrder(request.sortOrder());
    }

    public EducationalFutureGoal toFutureGoalEntity(EducationalDto.FutureGoalCreateRequest request) {
        EducationalFutureGoal entity = new EducationalFutureGoal();
        entity.setSectionType(request.type());
        entity.setIcon(request.icon());
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateFutureGoal(EducationalFutureGoal entity, EducationalDto.FutureGoalUpdateRequest request) {
        entity.setSectionType(request.type());
        entity.setIcon(request.icon());
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setSortOrder(request.sortOrder());
    }
}
