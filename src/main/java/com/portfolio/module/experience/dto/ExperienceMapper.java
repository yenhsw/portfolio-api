package com.portfolio.module.experience.dto;

import com.portfolio.module.experience.domain.ExperienceSectionConfig;
import com.portfolio.module.experience.domain.ExperienceWorkItem;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ExperienceMapper {

    public ExperienceDto.SectionConfigResponse toSectionResponse(ExperienceSectionConfig entity) {
        return new ExperienceDto.SectionConfigResponse(
            entity.getSectionType(),
            entity.getSectionTag(),
            entity.getTitleAccent(),
            entity.getTitleText(),
            entity.getSubtitle()
        );
    }

    public ExperienceDto.WorkExperienceResponse toWorkExperienceResponse(ExperienceWorkItem entity) {
        return new ExperienceDto.WorkExperienceResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getPosition(),
            entity.getPositionIcon(),
            entity.getCompany(),
            entity.getPeriod(),
            entity.getLocation(),
            entity.getDescription(),
            mapTechnologies(entity.getTechnologies()),
            mapResponsibilities(entity.getResponsibilities()),
            mapProjects(entity.getProjects()),
            mapAchievements(entity.getAchievements()),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public ExperienceDto.WorkExperiencePublicResponse toWorkExperiencePublicResponse(ExperienceWorkItem entity) {
        return new ExperienceDto.WorkExperiencePublicResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getPosition(),
            entity.getPositionIcon(),
            entity.getCompany(),
            entity.getPeriod(),
            entity.getLocation(),
            entity.getDescription(),
            mapTechnologies(entity.getTechnologies()),
            mapResponsibilities(entity.getResponsibilities()),
            mapProjects(entity.getProjects()),
            mapAchievements(entity.getAchievements()),
            entity.getSortOrder()
        );
    }

    public void updateSection(ExperienceSectionConfig entity, ExperienceDto.SectionConfigRequest request) {
        entity.setSectionType(request.type());
        entity.setSectionTag(request.sectionTag());
        entity.setTitleAccent(request.titleAccent());
        entity.setTitleText(request.titleText());
        entity.setSubtitle(request.subtitle());
    }

    public ExperienceWorkItem toWorkItemEntity(ExperienceDto.WorkExperienceCreateRequest request) {
        ExperienceWorkItem entity = new ExperienceWorkItem();
        entity.setSectionType(request.type());
        applyWorkItemFields(entity, request);
        entity.setIsActive(true);
        return entity;
    }

    public void updateWorkItem(ExperienceWorkItem entity, ExperienceDto.WorkExperienceUpdateRequest request) {
        entity.setSectionType(request.type());
        applyWorkItemFields(entity, request);
    }

    private void applyWorkItemFields(ExperienceWorkItem entity, ExperienceDto.WorkExperienceCreateRequest request) {
        entity.setPosition(request.position());
        entity.setPositionIcon(request.positionIcon());
        entity.setCompany(request.company());
        entity.setPeriod(request.period());
        entity.setLocation(request.location());
        entity.setDescription(request.description());
        entity.setTechnologies(toTechnologyJsonList(request.technologies()));
        entity.setResponsibilities(toResponsibilityJsonList(request.responsibilities()));
        entity.setProjects(toProjectJsonList(request.projects()));
        entity.setAchievements(toAchievementJsonList(request.achievements()));
        entity.setSortOrder(request.sortOrder());
    }

    private void applyWorkItemFields(ExperienceWorkItem entity, ExperienceDto.WorkExperienceUpdateRequest request) {
        entity.setPosition(request.position());
        entity.setPositionIcon(request.positionIcon());
        entity.setCompany(request.company());
        entity.setPeriod(request.period());
        entity.setLocation(request.location());
        entity.setDescription(request.description());
        entity.setTechnologies(toTechnologyJsonList(request.technologies()));
        entity.setResponsibilities(toResponsibilityJsonList(request.responsibilities()));
        entity.setProjects(toProjectJsonList(request.projects()));
        entity.setAchievements(toAchievementJsonList(request.achievements()));
        entity.setSortOrder(request.sortOrder());
    }

    private List<ExperienceDto.WorkTechnologyDto> mapTechnologies(
        List<ExperienceWorkItem.TechnologyJson> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return items.stream()
            .map(t -> new ExperienceDto.WorkTechnologyDto(t.getName(), t.getIcon()))
            .toList();
    }

    private List<ExperienceDto.WorkResponsibilityDto> mapResponsibilities(
        List<ExperienceWorkItem.ResponsibilityJson> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return items.stream()
            .map(r -> new ExperienceDto.WorkResponsibilityDto(r.getText(), r.getIcon()))
            .toList();
    }

    private List<ExperienceDto.WorkProjectDto> mapProjects(List<ExperienceWorkItem.ProjectJson> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return items.stream()
            .map(p -> new ExperienceDto.WorkProjectDto(p.getName(), p.getIcon()))
            .toList();
    }

    private List<ExperienceDto.WorkAchievementDto> mapAchievements(
        List<ExperienceWorkItem.AchievementJson> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return items.stream()
            .map(a -> new ExperienceDto.WorkAchievementDto(a.getValue(), a.getSuffix(), a.getLabel(), a.getIcon()))
            .toList();
    }

    private List<ExperienceWorkItem.TechnologyJson> toTechnologyJsonList(
        List<ExperienceDto.WorkTechnologyDto> items) {
        List<ExperienceWorkItem.TechnologyJson> result = new ArrayList<>();
        for (ExperienceDto.WorkTechnologyDto dto : items) {
            ExperienceWorkItem.TechnologyJson json = new ExperienceWorkItem.TechnologyJson();
            json.setName(dto.name());
            json.setIcon(dto.icon());
            result.add(json);
        }
        return result;
    }

    private List<ExperienceWorkItem.ResponsibilityJson> toResponsibilityJsonList(
        List<ExperienceDto.WorkResponsibilityDto> items) {
        List<ExperienceWorkItem.ResponsibilityJson> result = new ArrayList<>();
        for (ExperienceDto.WorkResponsibilityDto dto : items) {
            ExperienceWorkItem.ResponsibilityJson json = new ExperienceWorkItem.ResponsibilityJson();
            json.setText(dto.text());
            json.setIcon(dto.icon());
            result.add(json);
        }
        return result;
    }

    private List<ExperienceWorkItem.ProjectJson> toProjectJsonList(List<ExperienceDto.WorkProjectDto> items) {
        List<ExperienceWorkItem.ProjectJson> result = new ArrayList<>();
        for (ExperienceDto.WorkProjectDto dto : items) {
            ExperienceWorkItem.ProjectJson json = new ExperienceWorkItem.ProjectJson();
            json.setName(dto.name());
            json.setIcon(dto.icon());
            result.add(json);
        }
        return result;
    }

    private List<ExperienceWorkItem.AchievementJson> toAchievementJsonList(
        List<ExperienceDto.WorkAchievementDto> items) {
        List<ExperienceWorkItem.AchievementJson> result = new ArrayList<>();
        for (ExperienceDto.WorkAchievementDto dto : items) {
            ExperienceWorkItem.AchievementJson json = new ExperienceWorkItem.AchievementJson();
            json.setValue(dto.value());
            json.setSuffix(dto.suffix());
            json.setLabel(dto.label());
            json.setIcon(dto.icon());
            result.add(json);
        }
        return result;
    }
}
