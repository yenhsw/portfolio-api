package com.portfolio.module.contact.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class ContactDto {

    private ContactDto() {}

    public record SectionConfigResponse(
        int type,
        String sectionTag,
        String titleAccent,
        String titleText,
        String subtitle,
        String infoTitle,
        String formTitle,
        String socialTitle
    ) {}

    public record SectionConfigRequest(
        @NotNull Integer type,
        @NotBlank @Size(max = 100) String sectionTag,
        @NotBlank @Size(max = 100) String titleAccent,
        @NotBlank @Size(max = 100) String titleText,
        @NotBlank @Size(max = 500) String subtitle,
        @NotBlank @Size(max = 100) String infoTitle,
        @NotBlank @Size(max = 100) String formTitle,
        @NotBlank @Size(max = 100) String socialTitle
    ) {}

    public record InfoResponse(String id, int type, String label, String value, String link,
                               String iconSvg, int sortOrder, boolean isActive) {}

    public record InfoPublicResponse(String id, int type, String label, String value, String link,
                                     String iconSvg, int sortOrder) {}

    public record InfoCreateRequest(
        @NotNull Integer type,
        @NotBlank @Size(max = 100) String label,
        @NotBlank @Size(max = 200) String value,
        String link,
        @NotBlank String iconSvg,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record InfoUpdateRequest(
        @NotNull Integer type,
        @NotBlank @Size(max = 100) String label,
        @NotBlank @Size(max = 200) String value,
        String link,
        @NotBlank String iconSvg,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record SocialResponse(String id, int type, String name, String url, String color,
                                 String iconSvg, int sortOrder, boolean isActive) {}

    public record SocialPublicResponse(String id, int type, String name, String url, String color,
                                       String iconSvg, int sortOrder) {}

    public record SocialCreateRequest(
        @NotNull Integer type,
        @NotBlank @Size(max = 50) String name,
        @NotBlank String url,
        @NotBlank @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") String color,
        @NotBlank String iconSvg,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record SocialUpdateRequest(
        @NotNull Integer type,
        @NotBlank @Size(max = 50) String name,
        @NotBlank String url,
        @NotBlank @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") String color,
        @NotBlank String iconSvg,
        @NotNull @Min(1) Integer sortOrder
    ) {}

    public record MapResponse(int type, String icon, String text, String googleMapUrl, boolean isActive) {}

    public record MapRequest(
        @NotNull Integer type,
        String icon,
        @NotBlank @Size(max = 200) String text,
        String googleMapUrl,
        @NotNull Boolean isActive
    ) {}

    public record CtaResponse(int type, String title, String description, String primaryLabel,
                              String primaryLink, String secondaryLabel, String secondaryLink, boolean isActive) {}

    public record CtaRequest(
        @NotNull Integer type,
        @NotBlank String title,
        @NotBlank String description,
        @NotBlank String primaryLabel,
        @NotBlank String primaryLink,
        @NotBlank String secondaryLabel,
        @NotBlank String secondaryLink,
        @NotNull Boolean isActive
    ) {}

    public record FormResponse(int type, boolean enabled, int messageMaxLength, String successMessage) {}

    public record FormPublicResponse(int type, boolean enabled, int messageMaxLength, String successMessage) {}

    public record FormRequest(
        @NotNull Integer type,
        @NotNull Boolean enabled,
        @NotNull @Min(100) @Max(2000) Integer messageMaxLength,
        @NotBlank @Size(max = 300) String successMessage
    ) {}

    public record MailSendConfigResponse(
        boolean enabled,
        String smtpHost,
        int smtpPort,
        String smtpUsername,
        boolean smtpPasswordConfigured,
        String fromEmail,
        String subjectPrefix,
        String defaultEncoding,
        boolean smtpAuth,
        boolean startTlsEnable
    ) {}

    public record MailSendConfigRequest(
        @NotNull Boolean enabled,
        @NotBlank @Size(max = 255) String smtpHost,
        @NotNull @Min(1) @Max(65535) Integer smtpPort,
        @NotBlank @Email @Size(max = 255) String smtpUsername,
        @Size(max = 255) String smtpPassword,
        @NotBlank @Email @Size(max = 255) String fromEmail,
        @NotBlank @Size(max = 100) String subjectPrefix,
        @NotBlank @Size(max = 20) String defaultEncoding,
        @NotNull Boolean smtpAuth,
        @NotNull Boolean startTlsEnable
    ) {}

    public record MailReceiveConfigResponse(int type, String notificationEmail) {}

    public record MailReceiveConfigRequest(
        @NotNull Integer type,
        @NotBlank @Email @Size(max = 255) String notificationEmail
    ) {}

    public record StatusRequest(@NotNull Integer type, @NotNull Boolean isActive) {}

    public record PublicAggregateResponse(
        int type,
        SectionConfigResponse section,
        List<InfoPublicResponse> contactInfo,
        List<SocialPublicResponse> socialLinks,
        MapResponse map,
        CtaResponse cta,
        FormPublicResponse form
    ) {}
}
