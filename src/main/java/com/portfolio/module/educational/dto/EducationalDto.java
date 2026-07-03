package com.portfolio.module.educational.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class EducationalDto {

    private EducationalDto() {}

    public record SectionConfigResponse(
        int type,
        String sectionTag,
        String titleAccent,
        String titleText,
        String subtitle,
        String certificatesDividerText,
        String certificatesSubTitle,
        String futureGoalsDividerText,
        String futureGoalsSubTitle
    ) {}

    public record SectionConfigRequest(
        @NotNull Integer type,
        @NotBlank String sectionTag,
        @NotBlank String titleAccent,
        @NotBlank String titleText,
        @NotBlank String subtitle,
        @NotBlank String certificatesDividerText,
        @NotBlank String certificatesSubTitle,
        @NotBlank String futureGoalsDividerText,
        @NotBlank String futureGoalsSubTitle
    ) {}

    public record HighlightResponse(
        String id,
        int type,
        String icon,
        int valueNumber,
        String valueSuffix,
        String label,
        int sortOrder,
        boolean isActive
    ) {}

    public record HighlightCreateRequest(
        @NotNull Integer type,
        @NotBlank String icon,
        @NotNull Integer valueNumber,
        String valueSuffix,
        @NotBlank String label,
        @NotNull Integer sortOrder
    ) {}

    public record HighlightUpdateRequest(
        @NotNull Integer type,
        @NotBlank String icon,
        @NotNull Integer valueNumber,
        String valueSuffix,
        @NotBlank String label,
        @NotNull Integer sortOrder
    ) {}

    public record TimelineResponse(
        String id,
        int type,
        String icon,
        String institutionName,
        String courseName,
        String year,
        String description,
        List<String> technologies,
        int sortOrder,
        boolean isActive
    ) {}

    public record TimelineCreateRequest(
        @NotNull Integer type,
        @NotBlank String icon,
        @NotBlank String institutionName,
        @NotBlank String courseName,
        @NotBlank String year,
        @NotBlank String description,
        @NotEmpty List<String> technologies,
        @NotNull Integer sortOrder
    ) {}

    public record TimelineUpdateRequest(
        @NotNull Integer type,
        @NotBlank String icon,
        @NotBlank String institutionName,
        @NotBlank String courseName,
        @NotBlank String year,
        @NotBlank String description,
        @NotEmpty List<String> technologies,
        @NotNull Integer sortOrder
    ) {}

    public record CertificateResponse(
        String id,
        int type,
        String icon,
        String name,
        String provider,
        String year,
        String badge,
        int sortOrder,
        boolean isActive
    ) {}

    public record CertificateCreateRequest(
        @NotNull Integer type,
        @NotBlank String icon,
        @NotBlank String name,
        @NotBlank String provider,
        @NotBlank String year,
        @NotBlank String badge,
        @NotNull Integer sortOrder
    ) {}

    public record CertificateUpdateRequest(
        @NotNull Integer type,
        @NotBlank String icon,
        @NotBlank String name,
        @NotBlank String provider,
        @NotBlank String year,
        @NotBlank String badge,
        @NotNull Integer sortOrder
    ) {}

    public record FutureGoalResponse(
        String id,
        int type,
        String icon,
        String title,
        String description,
        int sortOrder,
        boolean isActive
    ) {}

    public record FutureGoalCreateRequest(
        @NotNull Integer type,
        @NotBlank String icon,
        @NotBlank String title,
        @NotBlank String description,
        @NotNull Integer sortOrder
    ) {}

    public record FutureGoalUpdateRequest(
        @NotNull Integer type,
        @NotBlank String icon,
        @NotBlank String title,
        @NotBlank String description,
        @NotNull Integer sortOrder
    ) {}

    public record StatusRequest(
        @NotNull Integer type,
        @NotNull Boolean isActive
    ) {}

    public record PublicAggregateResponse(
        int type,
        SectionConfigResponse section,
        List<HighlightResponse> highlights,
        List<TimelineResponse> timeline,
        List<CertificateResponse> certificates,
        List<FutureGoalResponse> futureGoals
    ) {}
}
