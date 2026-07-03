package com.portfolio.module.skills.dto;

import com.portfolio.module.skills.domain.SkillsCategory;
import com.portfolio.module.skills.domain.SkillsItem;
import com.portfolio.module.skills.domain.SkillsSectionConfig;
import com.portfolio.module.skills.domain.SkillsStatistic;
import org.springframework.stereotype.Component;

@Component
public class SkillsMapper {

    public SkillsDto.SectionConfigResponse toSectionResponse(SkillsSectionConfig entity) {
        return new SkillsDto.SectionConfigResponse(
            entity.getSectionType(),
            entity.getSectionTag(),
            entity.getTitleAccent(),
            entity.getTitleText(),
            entity.getSubtitle()
        );
    }

    public SkillsDto.StatisticResponse toStatisticResponse(SkillsStatistic entity) {
        return new SkillsDto.StatisticResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getValueNumber(),
            entity.getValueSuffix(),
            entity.getLabel(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public SkillsDto.StatisticPublicResponse toStatisticPublicResponse(SkillsStatistic entity) {
        return new SkillsDto.StatisticPublicResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getValueNumber(),
            entity.getValueSuffix(),
            entity.getLabel(),
            entity.getSortOrder()
        );
    }

    public SkillsDto.CategoryResponse toCategoryResponse(SkillsCategory entity) {
        return new SkillsDto.CategoryResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getName(),
            entity.getIcon(),
            entity.getColor(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public SkillsDto.SkillResponse toSkillResponse(SkillsItem entity) {
        return new SkillsDto.SkillResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getCategoryId().toString(),
            entity.getName(),
            entity.getLogo(),
            entity.getLevel(),
            entity.getSortOrder(),
            Boolean.TRUE.equals(entity.getIsActive())
        );
    }

    public SkillsDto.SkillPublicResponse toSkillPublicResponse(SkillsItem entity) {
        return new SkillsDto.SkillPublicResponse(
            entity.getId().toString(),
            entity.getSectionType(),
            entity.getName(),
            entity.getLogo(),
            entity.getLevel(),
            entity.getSortOrder()
        );
    }

    public void updateSection(SkillsSectionConfig entity, SkillsDto.SectionConfigRequest request) {
        entity.setSectionType(request.type());
        entity.setSectionTag(request.sectionTag());
        entity.setTitleAccent(request.titleAccent());
        entity.setTitleText(request.titleText());
        entity.setSubtitle(request.subtitle() != null ? request.subtitle() : "");
    }

    public SkillsStatistic toStatisticEntity(SkillsDto.StatisticCreateRequest request) {
        SkillsStatistic entity = new SkillsStatistic();
        entity.setSectionType(request.type());
        entity.setValueNumber(request.valueNumber());
        entity.setValueSuffix(request.valueSuffix());
        entity.setLabel(request.label());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateStatistic(SkillsStatistic entity, SkillsDto.StatisticUpdateRequest request) {
        entity.setSectionType(request.type());
        entity.setValueNumber(request.valueNumber());
        entity.setValueSuffix(request.valueSuffix());
        entity.setLabel(request.label());
        entity.setSortOrder(request.sortOrder());
    }

    public SkillsCategory toCategoryEntity(SkillsDto.CategoryCreateRequest request) {
        SkillsCategory entity = new SkillsCategory();
        entity.setSectionType(request.type());
        entity.setName(request.name());
        entity.setIcon(request.icon());
        entity.setColor(request.color());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateCategory(SkillsCategory entity, SkillsDto.CategoryUpdateRequest request) {
        entity.setSectionType(request.type());
        entity.setName(request.name());
        entity.setIcon(request.icon());
        entity.setColor(request.color());
        entity.setSortOrder(request.sortOrder());
    }

    public SkillsItem toSkillEntity(SkillsDto.SkillCreateRequest request, java.util.UUID categoryId) {
        SkillsItem entity = new SkillsItem();
        entity.setSectionType(request.type());
        entity.setCategoryId(categoryId);
        entity.setName(request.name());
        entity.setLogo(request.logo());
        entity.setLevel(request.level());
        entity.setSortOrder(request.sortOrder());
        entity.setIsActive(true);
        return entity;
    }

    public void updateSkill(SkillsItem entity, SkillsDto.SkillUpdateRequest request, java.util.UUID categoryId) {
        entity.setSectionType(request.type());
        entity.setCategoryId(categoryId);
        entity.setName(request.name());
        entity.setLogo(request.logo());
        entity.setLevel(request.level());
        entity.setSortOrder(request.sortOrder());
    }
}
