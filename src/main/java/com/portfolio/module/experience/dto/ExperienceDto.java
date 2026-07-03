package com.portfolio.module.experience.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class ExperienceDto {

    private ExperienceDto() {}

    public record SectionConfigResponse(
        int type,
        String sectionTag,
        String titleAccent,
        String titleText,
        String subtitle
    ) {}

    public record SectionConfigRequest(
        @NotNull Integer type,
        @NotBlank String sectionTag,
        @NotBlank String titleAccent,
        @NotBlank String titleText,
        @NotBlank String subtitle
    ) {}

    public record WorkTechnologyDto(
        @NotBlank String name,
        String icon
    ) {}

    public record WorkResponsibilityDto(
        @NotBlank @Size(max = 300) String text,
        String icon
    ) {}

    public record WorkProjectDto(
        @NotBlank String name,
        String icon
    ) {}

    public record WorkAchievementDto(
        @NotNull @Min(0) Integer value,
        String suffix,
        @NotBlank String label,
        String icon
    ) {}

    public record WorkExperienceResponse(
        String id,
        int type,
        String position,
        String positionIcon,
        String company,
        String period,
        String location,
        String description,
        List<WorkTechnologyDto> technologies,
        List<WorkResponsibilityDto> responsibilities,
        List<WorkProjectDto> projects,
        List<WorkAchievementDto> achievements,
        int sortOrder,
        boolean isActive
    ) {}

    public record WorkExperiencePublicResponse(
        String id,
        int type,
        String position,
        String positionIcon,
        String company,
        String period,
        String location,
        String description,
        List<WorkTechnologyDto> technologies,
        List<WorkResponsibilityDto> responsibilities,
        List<WorkProjectDto> projects,
        List<WorkAchievementDto> achievements,
        int sortOrder
    ) {}

    public record WorkExperienceCreateRequest(
        @NotNull Integer type,
        @NotBlank @Size(min = 2, max = 100) String position,
        @NotBlank String positionIcon,
        @NotBlank @Size(min = 2, max = 100) String company,
        @NotBlank @Size(min = 2, max = 50) String period,
        @NotBlank @Size(max = 100) String location,
        @NotBlank @Size(max = 1000) String description,
        @NotNull @Size(max = 30) List<@Valid WorkTechnologyDto> technologies,
        @NotNull @Size(max = 20) List<@Valid WorkResponsibilityDto> responsibilities,
        @NotNull @Size(max = 15) List<@Valid WorkProjectDto> projects,
        @NotNull @Size(max = 10) List<@Valid WorkAchievementDto> achievements,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record WorkExperienceUpdateRequest(
        @NotNull Integer type,
        @NotBlank @Size(min = 2, max = 100) String position,
        @NotBlank String positionIcon,
        @NotBlank @Size(min = 2, max = 100) String company,
        @NotBlank @Size(min = 2, max = 50) String period,
        @NotBlank @Size(max = 100) String location,
        @NotBlank @Size(max = 1000) String description,
        @NotNull @Size(max = 30) List<@Valid WorkTechnologyDto> technologies,
        @NotNull @Size(max = 20) List<@Valid WorkResponsibilityDto> responsibilities,
        @NotNull @Size(max = 15) List<@Valid WorkProjectDto> projects,
        @NotNull @Size(max = 10) List<@Valid WorkAchievementDto> achievements,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record StatusRequest(
        @NotNull Integer type,
        @NotNull Boolean isActive
    ) {}

    public record PublicAggregateResponse(
        int type,
        SectionConfigResponse section,
        List<WorkExperiencePublicResponse> experiences
    ) {}
}
