package com.portfolio.module.contact;

import com.portfolio.module.contact.dto.ContactDto;
import com.portfolio.shared.response.ApiResponse;
import com.portfolio.shared.response.ResponseHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/contact")
@RequiredArgsConstructor
@Tag(name = "Contact Public", description = "Dữ liệu section Contact cho trang Home (#contact) — không cần token")
public class ContactPublicController {

    private final ContactService contactService;

    @Operation(summary = "Lấy dữ liệu Contact tổng hợp (section, info, social, map, cta, form — chỉ active)")
    @GetMapping
    public ResponseEntity<ApiResponse<ContactDto.PublicAggregateResponse>> getPublicContact(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.getPublicAggregate(type)));
    }
}
