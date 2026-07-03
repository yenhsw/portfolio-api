package com.portfolio.module.hero.dto;

import com.portfolio.module.hero.domain.HeroButtonBorderBeam;
import com.portfolio.module.hero.domain.HeroButtonVariant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class HeroDto {

    private HeroDto() {}

    public record SectionConfigResponse(
        int type,
        String greeting,
        String nameText,
        String nameAccent,
        String description,
        String typingPrefix
    ) {}

    public record SectionConfigRequest(
        @NotNull Integer type,
        @NotBlank String greeting,
        @NotBlank String nameText,
        @NotBlank String nameAccent,
        @NotBlank String description,
        String typingPrefix
    ) {}

    public record AvatarResponse(
        int type,
        String imageUrl,
        String alt,
        String fallbackInitials,
        boolean isActive
    ) {}

    public record AvatarRequest(
        @NotNull Integer type,
        @NotBlank String imageUrl,
        @NotBlank String alt,
        @NotBlank @Size(max = 4) String fallbackInitials,
        @NotNull Boolean isActive
    ) {}

    public record ButtonsResponse(
        int type,
        String contactLabel,
        String contactScrollTarget,
        HeroButtonVariant contactVariant,
        HeroButtonBorderBeam contactBorderBeam,
        boolean contactEnabled,
        String cvLabel,
        String cvUrl,
        HeroButtonVariant cvVariant,
        HeroButtonBorderBeam cvBorderBeam,
        boolean cvEnabled
    ) {}

    public record ButtonsRequest(
        @NotNull Integer type,
        @NotBlank String contactLabel,
        @NotBlank String contactScrollTarget,
        @NotNull HeroButtonVariant contactVariant,
        @NotNull HeroButtonBorderBeam contactBorderBeam,
        @NotNull Boolean contactEnabled,
        @NotBlank String cvLabel,
        @NotBlank String cvUrl,
        @NotNull HeroButtonVariant cvVariant,
        @NotNull HeroButtonBorderBeam cvBorderBeam,
        @NotNull Boolean cvEnabled
    ) {}

    public record TypingLineResponse(
        String id,
        int type,
        String text,
        int sortOrder,
        boolean isActive
    ) {}

    public record TypingLineCreateRequest(
        @NotNull Integer type,
        @NotBlank String text,
        @NotNull Integer sortOrder
    ) {}

    public record TypingLineUpdateRequest(
        @NotNull Integer type,
        @NotBlank String text,
        @NotNull Integer sortOrder,
        @NotNull Boolean isActive
    ) {}

    public record SocialLinkResponse(
        String id,
        int type,
        String name,
        String icon,
        String url,
        int sortOrder,
        boolean isActive
    ) {}

    public record SocialLinkCreateRequest(
        @NotNull Integer type,
        @NotBlank String name,
        @NotBlank String icon,
        @NotBlank String url,
        @NotNull Integer sortOrder
    ) {}

    public record SocialLinkUpdateRequest(
        @NotNull Integer type,
        @NotBlank String name,
        @NotBlank String icon,
        @NotBlank String url,
        @NotNull Integer sortOrder,
        @NotNull Boolean isActive
    ) {}

    public record StatusRequest(
        @NotNull Integer type,
        @NotNull Boolean isActive
    ) {}

    public record PublicAggregateResponse(
        int type,
        SectionConfigResponse section,
        AvatarResponse avatar,
        ButtonsResponse buttons,
        List<TypingLineResponse> typingLines,
        List<SocialLinkResponse> socialLinks
    ) {}
}
