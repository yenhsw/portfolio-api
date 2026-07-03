package com.portfolio.module.message;

import com.portfolio.module.message.dto.MessageDto;
import com.portfolio.shared.response.ApiResponse;
import com.portfolio.shared.response.ResponseHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
@Validated
@Tag(name = "Contact", description = "Public contact form submit — không cần JWT")
public class ContactSubmitController {

    private final MessageService messageService;

    @Operation(summary = "Gửi tin nhắn liên hệ từ form public")
    @PostMapping
    public ResponseEntity<ApiResponse<MessageDto.SubmitResponse>> submit(
            @Valid @RequestBody MessageDto.SubmitRequest request,
            HttpServletRequest httpRequest) {
        String clientIp = resolveClientIp(httpRequest);
        MessageDto.SubmitResponse response = messageService.submitContactMessage(request, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(response));
    }

    private static String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
