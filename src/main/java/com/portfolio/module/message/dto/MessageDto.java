package com.portfolio.module.message.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public final class MessageDto {

    private MessageDto() {}

    public record SubmitRequest(
        @NotNull Integer type,
        @NotBlank @Size(min = 2, max = 100) String fullName,
        @NotBlank @Email String email,
        @Size(max = 20) String phone,
        @NotBlank @Size(max = 150) String subject,
        @NotBlank @Size(min = 10, max = 2000) String message
    ) {}

    public record SubmitResponse(String id, Instant createdAt) {}

    public record MessageResponse(
        String id,
        Integer type,
        String fullName,
        String email,
        String phone,
        String subject,
        String message,
        String priority,
        String status,
        boolean isStarred,
        boolean isRead,
        String folder,
        List<Object> attachments,
        List<Object> replies,
        Instant createdAt,
        Instant updatedAt
    ) {}

    public record ReadRequest(@NotNull Boolean isRead) {}

    public record StarRequest(@NotNull Boolean isStarred) {}
}
