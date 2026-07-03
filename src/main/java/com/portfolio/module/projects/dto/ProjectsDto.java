package com.portfolio.module.projects.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class ProjectsDto {

    private ProjectsDto() {}

    public static final String STATUS_PATTERN = "^(completed|in-progress|private|open-source)$";
    public static final String TECH_CATEGORY_PATTERN = "^(frontend|backend|database|devops)$";
    public static final String FILTER_KEY_PATTERN = "^[a-z0-9.-]+$";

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
        @NotBlank @Size(max = 500) String subtitle
    ) {}

    public record FilterResponse(
        String id,
        int type,
        String key,
        String label,
        int sortOrder,
        boolean isActive
    ) {}

    public record FilterPublicResponse(
        String id,
        int type,
        String key,
        String label,
        int sortOrder
    ) {}

    public record FilterCreateRequest(
        @NotNull Integer type,
        @NotBlank @Size(min = 1, max = 50) @Pattern(regexp = FILTER_KEY_PATTERN) String key,
        @NotBlank @Size(min = 1, max = 50) String label,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record FilterUpdateRequest(
        @NotNull Integer type,
        @NotBlank @Size(min = 1, max = 50) @Pattern(regexp = FILTER_KEY_PATTERN) String key,
        @NotBlank @Size(min = 1, max = 50) String label,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record ProjectTechnologyDto(
        @NotBlank String name,
        @NotBlank @Pattern(regexp = TECH_CATEGORY_PATTERN) String category
    ) {}

    public record ProjectStatisticDto(
        @NotBlank String label,
        @NotBlank @Size(max = 20) String value,
        String icon
    ) {}

    public record ProjectResponse(
        String id,
        int type,
        String name,
        String role,
        String description,
        String longDescription,
        List<ProjectTechnologyDto> technologies,
        String status,
        boolean isFeatured,
        boolean isActive,
        String image,
        String demoUrl,
        String githubUrl,
        List<ProjectStatisticDto> statistics,
        String startDate,
        String endDate,
        List<String> responsibilities,
        List<String> features,
        List<String> achievements,
        int teamSize,
        String duration,
        int sortOrder
    ) {}

    public record ProjectPublicResponse(
        String id,
        int type,
        String name,
        String role,
        String description,
        List<ProjectTechnologyDto> technologies,
        String status,
        boolean isFeatured,
        String demoUrl,
        String githubUrl,
        List<ProjectStatisticDto> statistics,
        String startDate,
        String endDate,
        List<String> responsibilities,
        List<String> features,
        int teamSize,
        String duration,
        int sortOrder
    ) {}

    public record ProjectCreateRequest(
        @NotNull Integer type,
        @NotBlank @Size(min = 3, max = 120) String name,
        @NotBlank String role,
        @NotBlank @Size(min = 10, max = 500) String description,
        String longDescription,
        @NotNull @Size(max = 20) List<@Valid ProjectTechnologyDto> technologies,
        @NotBlank @Pattern(regexp = STATUS_PATTERN) String status,
        @NotNull Boolean isFeatured,
        String image,
        String demoUrl,
        String githubUrl,
        @NotNull List<@Valid ProjectStatisticDto> statistics,
        @NotBlank String startDate,
        @NotBlank String endDate,
        @NotNull List<String> responsibilities,
        @NotNull List<String> features,
        @NotNull List<String> achievements,
        @NotNull @Min(1) @Max(100) Integer teamSize,
        @NotBlank String duration,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record ProjectUpdateRequest(
        @NotNull Integer type,
        @NotBlank @Size(min = 3, max = 120) String name,
        @NotBlank String role,
        @NotBlank @Size(min = 10, max = 500) String description,
        String longDescription,
        @NotNull @Size(max = 20) List<@Valid ProjectTechnologyDto> technologies,
        @NotBlank @Pattern(regexp = STATUS_PATTERN) String status,
        @NotNull Boolean isFeatured,
        String image,
        String demoUrl,
        String githubUrl,
        @NotNull List<@Valid ProjectStatisticDto> statistics,
        @NotBlank String startDate,
        @NotBlank String endDate,
        @NotNull List<String> responsibilities,
        @NotNull List<String> features,
        @NotNull List<String> achievements,
        @NotNull @Min(1) @Max(100) Integer teamSize,
        @NotBlank String duration,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record StatusRequest(
        @NotNull Integer type,
        @NotNull Boolean isActive
    ) {}

    public record FeaturedRequest(
        @NotNull Integer type,
        @NotNull Boolean isFeatured
    ) {}

    public record PublicAggregateResponse(
        int type,
        SectionConfigResponse section,
        List<FilterPublicResponse> filters,
        List<ProjectPublicResponse> projects
    ) {}
}
