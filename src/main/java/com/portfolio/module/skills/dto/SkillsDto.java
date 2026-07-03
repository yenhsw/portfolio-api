package com.portfolio.module.skills.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class SkillsDto {

    private SkillsDto() {}

    public record SectionConfigResponse(
        int type,
        String sectionTag,
        String titleAccent,
        String titleText,
        String subtitle
    ) {}

    public record SectionConfigRequest(
        @NotNull Integer type,
        @NotBlank @Size(min = 1, max = 100) String sectionTag,
        @NotBlank @Size(min = 1, max = 100) String titleAccent,
        @NotBlank @Size(min = 1, max = 100) String titleText,
        @Size(max = 500) String subtitle
    ) {}

    public record StatisticResponse(
        String id,
        int type,
        int valueNumber,
        String valueSuffix,
        String label,
        int sortOrder,
        boolean isActive
    ) {}

    public record StatisticPublicResponse(
        String id,
        int type,
        int valueNumber,
        String valueSuffix,
        String label,
        int sortOrder
    ) {}

    public record StatisticCreateRequest(
        @NotNull Integer type,
        @NotNull @Min(0) Integer valueNumber,
        String valueSuffix,
        @NotBlank String label,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record StatisticUpdateRequest(
        @NotNull Integer type,
        @NotNull @Min(0) Integer valueNumber,
        String valueSuffix,
        @NotBlank String label,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record CategoryResponse(
        String id,
        int type,
        String name,
        String icon,
        String color,
        int sortOrder,
        boolean isActive
    ) {}

    public record CategoryCreateRequest(
        @NotNull Integer type,
        @NotBlank @Size(min = 2, max = 50) String name,
        String icon,
        @NotBlank @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") String color,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record CategoryUpdateRequest(
        @NotNull Integer type,
        @NotBlank @Size(min = 2, max = 50) String name,
        String icon,
        @NotBlank @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") String color,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record SkillResponse(
        String id,
        int type,
        String categoryId,
        String name,
        String logo,
        int level,
        int sortOrder,
        boolean isActive
    ) {}

    public record SkillPublicResponse(
        String id,
        int type,
        String name,
        String logo,
        int level,
        int sortOrder
    ) {}

    public record SkillCreateRequest(
        @NotNull Integer type,
        @NotBlank String categoryId,
        @NotBlank @Size(min = 1, max = 50) String name,
        String logo,
        @NotNull @Min(0) @Max(100) Integer level,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record SkillUpdateRequest(
        @NotNull Integer type,
        @NotBlank String categoryId,
        @NotBlank @Size(min = 1, max = 50) String name,
        String logo,
        @NotNull @Min(0) @Max(100) Integer level,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record CategoryPublicResponse(
        String id,
        int type,
        String name,
        String icon,
        String color,
        int sortOrder,
        List<SkillPublicResponse> skills
    ) {}

    public record StatusRequest(
        @NotNull Integer type,
        @NotNull Boolean isActive
    ) {}

    public record PublicAggregateResponse(
        int type,
        SectionConfigResponse section,
        List<StatisticPublicResponse> statistics,
        List<CategoryPublicResponse> categories
    ) {}
}
