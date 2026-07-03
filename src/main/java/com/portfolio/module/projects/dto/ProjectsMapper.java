package com.portfolio.module.projects.dto;

import com.portfolio.module.projects.ProjectsConstants;
import com.portfolio.module.projects.domain.ProjectsFilter;
import com.portfolio.module.projects.domain.ProjectsItem;
import com.portfolio.module.projects.domain.ProjectsSectionConfig;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Component
public class ProjectsMapper {

    public ProjectsDto.SectionConfigResponse toSectionResponse(ProjectsSectionConfig entity) {
        return new ProjectsDto.SectionConfigResponse(
            entity.getSectionType(),
            entity.getSectionTag(),
            entity.getTitleAccent(),
            entity.getTitleText(),
            entity.getSubtitle()
        );
    }

    public ProjectsDto.FilterResponse toFilterResponse(ProjectsFilter entity) {
        return new ProjectsDto.FilterResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getFilterKey(),
            entity.getLabel(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public ProjectsDto.FilterPublicResponse toFilterPublicResponse(ProjectsFilter entity) {
        return new ProjectsDto.FilterPublicResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getFilterKey(),
            entity.getLabel(),
            entity.getSortOrder()
        );
    }

    public ProjectsDto.ProjectResponse toProjectResponse(ProjectsItem entity) {
        return new ProjectsDto.ProjectResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getName(),
            entity.getRole(),
            entity.getDescription(),
            entity.getLongDescription(),
            mapTechnologies(entity.getTechnologies()),
            entity.getStatus(),
            Boolean.TRUE.equals(entity.getIsFeatured()),
            Boolean.TRUE.equals(entity.getIsActive()),
            entity.getImage(),
            entity.getDemoUrl(),
            entity.getGithubUrl(),
            mapStatistics(entity.getStatistics()),
            entity.getStartDate(),
            entity.getEndDate(),
            copyList(entity.getResponsibilities()),
            copyList(entity.getFeatures()),
            copyList(entity.getAchievements()),
            entity.getTeamSize(),
            entity.getDuration(),
            entity.getSortOrder()
        );
    }

    public ProjectsDto.ProjectPublicResponse toProjectPublicResponse(ProjectsItem entity) {
        return new ProjectsDto.ProjectPublicResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getName(),
            entity.getRole(),
            entity.getDescription(),
            mapTechnologies(entity.getTechnologies()),
            entity.getStatus(),
            Boolean.TRUE.equals(entity.getIsFeatured()),
            entity.getDemoUrl(),
            entity.getGithubUrl(),
            mapStatistics(entity.getStatistics()),
            entity.getStartDate(),
            entity.getEndDate(),
            copyList(entity.getResponsibilities()),
            copyList(entity.getFeatures()),
            entity.getTeamSize(),
            entity.getDuration(),
            entity.getSortOrder()
        );
    }

    public void updateSection(ProjectsSectionConfig entity, ProjectsDto.SectionConfigRequest request) {
        entity.setSectionType(request.type());
        entity.setSectionTag(request.sectionTag());
        entity.setTitleAccent(request.titleAccent());
        entity.setTitleText(request.titleText());
        entity.setSubtitle(request.subtitle());
    }

    public ProjectsFilter toFilterEntity(ProjectsDto.FilterCreateRequest request) {
        ProjectsFilter entity = new ProjectsFilter();
        entity.setSectionType(request.type());
        entity.setFilterKey(request.key().toLowerCase());
        entity.setLabel(request.label());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateFilter(ProjectsFilter entity, ProjectsDto.FilterUpdateRequest request) {
        entity.setSectionType(request.type());
        if (!ProjectsConstants.FILTER_KEY_ALL.equals(entity.getFilterKey())) {
            entity.setFilterKey(request.key().toLowerCase());
        }
        entity.setLabel(request.label());
        entity.setSortOrder(request.sortOrder());
    }

    public ProjectsItem toProjectEntity(ProjectsDto.ProjectCreateRequest request) {
        ProjectsItem entity = new ProjectsItem();
        entity.setSectionType(request.type());
        applyProjectFields(entity, request);
        entity.setIsActive(true);
        return entity;
    }

    public void updateProject(ProjectsItem entity, ProjectsDto.ProjectUpdateRequest request) {
        entity.setSectionType(request.type());
        applyProjectFields(entity, request);
    }

    private void applyProjectFields(ProjectsItem entity, ProjectsDto.ProjectCreateRequest request) {
        entity.setName(request.name());
        entity.setRole(request.role());
        entity.setDescription(request.description());
        entity.setLongDescription(request.longDescription());
        entity.setTechnologies(toTechnologyJsonList(request.technologies()));
        entity.setStatus(request.status());
        entity.setIsFeatured(request.isFeatured());
        entity.setImage(request.image());
        entity.setDemoUrl(blankToNull(request.demoUrl()));
        entity.setGithubUrl(blankToNull(request.githubUrl()));
        entity.setStatistics(toStatisticJsonList(request.statistics()));
        entity.setStartDate(request.startDate());
        entity.setEndDate(request.endDate());
        entity.setResponsibilities(new ArrayList<>(request.responsibilities()));
        entity.setFeatures(new ArrayList<>(request.features()));
        entity.setAchievements(new ArrayList<>(request.achievements()));
        entity.setTeamSize(request.teamSize());
        entity.setDuration(request.duration());
        entity.setSortOrder(request.sortOrder());
    }

    private void applyProjectFields(ProjectsItem entity, ProjectsDto.ProjectUpdateRequest request) {
        entity.setName(request.name());
        entity.setRole(request.role());
        entity.setDescription(request.description());
        entity.setLongDescription(request.longDescription());
        entity.setTechnologies(toTechnologyJsonList(request.technologies()));
        entity.setStatus(request.status());
        entity.setIsFeatured(request.isFeatured());
        entity.setImage(request.image());
        entity.setDemoUrl(blankToNull(request.demoUrl()));
        entity.setGithubUrl(blankToNull(request.githubUrl()));
        entity.setStatistics(toStatisticJsonList(request.statistics()));
        entity.setStartDate(request.startDate());
        entity.setEndDate(request.endDate());
        entity.setResponsibilities(new ArrayList<>(request.responsibilities()));
        entity.setFeatures(new ArrayList<>(request.features()));
        entity.setAchievements(new ArrayList<>(request.achievements()));
        entity.setTeamSize(request.teamSize());
        entity.setDuration(request.duration());
        entity.setSortOrder(request.sortOrder());
    }

    private List<ProjectsDto.ProjectTechnologyDto> mapTechnologies(List<ProjectsItem.TechnologyJson> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return items.stream()
            .map(t -> new ProjectsDto.ProjectTechnologyDto(t.getName(), t.getCategory()))
            .toList();
    }

    private List<ProjectsDto.ProjectStatisticDto> mapStatistics(List<ProjectsItem.StatisticJson> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return items.stream()
            .map(s -> new ProjectsDto.ProjectStatisticDto(s.getLabel(), s.getValue(), s.getIcon()))
            .toList();
    }

    private List<ProjectsItem.TechnologyJson> toTechnologyJsonList(List<ProjectsDto.ProjectTechnologyDto> items) {
        List<ProjectsItem.TechnologyJson> result = new ArrayList<>();
        for (ProjectsDto.ProjectTechnologyDto dto : items) {
            ProjectsItem.TechnologyJson json = new ProjectsItem.TechnologyJson();
            json.setName(dto.name());
            json.setCategory(dto.category());
            result.add(json);
        }
        return result;
    }

    private List<ProjectsItem.StatisticJson> toStatisticJsonList(List<ProjectsDto.ProjectStatisticDto> items) {
        List<ProjectsItem.StatisticJson> result = new ArrayList<>();
        for (ProjectsDto.ProjectStatisticDto dto : items) {
            ProjectsItem.StatisticJson json = new ProjectsItem.StatisticJson();
            json.setLabel(dto.label());
            json.setValue(dto.value());
            json.setIcon(dto.icon());
            result.add(json);
        }
        return result;
    }

    private List<String> copyList(List<String> items) {
        return items != null ? List.copyOf(items) : List.of();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }
}
