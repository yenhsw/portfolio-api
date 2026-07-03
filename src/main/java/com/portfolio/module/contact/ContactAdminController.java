package com.portfolio.module.contact;

import com.portfolio.module.contact.dto.ContactDto;
import com.portfolio.shared.response.ApiResponse;
import com.portfolio.shared.response.ResponseHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/contact")
@RequiredArgsConstructor
@Validated
@Tag(name = "Contact Admin", description = "Quản lý section Contact (type = 1) — cần Bearer JWT ADMIN")
public class ContactAdminController {

    private final ContactService contactService;
    private final ContactMailConfigService mailConfigService;

    @Operation(summary = "Lấy cấu hình section Contact")
    @GetMapping("/section")
    public ResponseEntity<ApiResponse<ContactDto.SectionConfigResponse>> getSection(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.getSection(type)));
    }

    @Operation(summary = "Cập nhật cấu hình section Contact")
    @PutMapping("/section")
    public ResponseEntity<ApiResponse<ContactDto.SectionConfigResponse>> upsertSection(
            @Valid @RequestBody ContactDto.SectionConfigRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.upsertSection(request)));
    }

    @Operation(summary = "Danh sách thông tin liên hệ (admin)")
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<List<ContactDto.InfoResponse>>> listInfo(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.listInfo(type)));
    }

    @Operation(summary = "Tạo thông tin liên hệ")
    @PostMapping("/info")
    public ResponseEntity<ApiResponse<ContactDto.InfoResponse>> createInfo(
            @Valid @RequestBody ContactDto.InfoCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(contactService.createInfo(request)));
    }

    @Operation(summary = "Cập nhật thông tin liên hệ")
    @PutMapping("/info/{id}")
    public ResponseEntity<ApiResponse<ContactDto.InfoResponse>> updateInfo(
            @PathVariable UUID id,
            @Valid @RequestBody ContactDto.InfoUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.updateInfo(id, request)));
    }

    @Operation(summary = "Xóa thông tin liên hệ (soft delete)")
    @DeleteMapping("/info/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteInfo(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        contactService.deleteInfo(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa thông tin liên hệ"));
    }

    @Operation(summary = "Bật/tắt thông tin liên hệ")
    @PatchMapping("/info/{id}/status")
    public ResponseEntity<ApiResponse<ContactDto.InfoResponse>> patchInfoStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ContactDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.patchInfoStatus(id, request)));
    }

    @Operation(summary = "Danh sách liên kết mạng xã hội (admin)")
    @GetMapping("/social")
    public ResponseEntity<ApiResponse<List<ContactDto.SocialResponse>>> listSocial(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.listSocial(type)));
    }

    @Operation(summary = "Tạo liên kết mạng xã hội")
    @PostMapping("/social")
    public ResponseEntity<ApiResponse<ContactDto.SocialResponse>> createSocial(
            @Valid @RequestBody ContactDto.SocialCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(contactService.createSocial(request)));
    }

    @Operation(summary = "Cập nhật liên kết mạng xã hội")
    @PutMapping("/social/{id}")
    public ResponseEntity<ApiResponse<ContactDto.SocialResponse>> updateSocial(
            @PathVariable UUID id,
            @Valid @RequestBody ContactDto.SocialUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.updateSocial(id, request)));
    }

    @Operation(summary = "Xóa liên kết mạng xã hội (soft delete)")
    @DeleteMapping("/social/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSocial(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        contactService.deleteSocial(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa liên kết mạng xã hội"));
    }

    @Operation(summary = "Bật/tắt liên kết mạng xã hội")
    @PatchMapping("/social/{id}/status")
    public ResponseEntity<ApiResponse<ContactDto.SocialResponse>> patchSocialStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ContactDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.patchSocialStatus(id, request)));
    }

    @Operation(summary = "Lấy cấu hình bản đồ Google Maps")
    @GetMapping("/map")
    public ResponseEntity<ApiResponse<ContactDto.MapResponse>> getMap(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.getMap(type)));
    }

    @Operation(summary = "Cập nhật cấu hình bản đồ Google Maps")
    @PutMapping("/map")
    public ResponseEntity<ApiResponse<ContactDto.MapResponse>> upsertMap(
            @Valid @RequestBody ContactDto.MapRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.upsertMap(request)));
    }

    @Operation(summary = "Lấy cấu hình CTA (call-to-action)")
    @GetMapping("/cta")
    public ResponseEntity<ApiResponse<ContactDto.CtaResponse>> getCta(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.getCta(type)));
    }

    @Operation(summary = "Cập nhật cấu hình CTA (call-to-action)")
    @PutMapping("/cta")
    public ResponseEntity<ApiResponse<ContactDto.CtaResponse>> upsertCta(
            @Valid @RequestBody ContactDto.CtaRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.upsertCta(request)));
    }

    @Operation(summary = "Lấy cấu hình form liên hệ")
    @GetMapping("/form")
    public ResponseEntity<ApiResponse<ContactDto.FormResponse>> getForm(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.getForm(type)));
    }

    @Operation(summary = "Cập nhật cấu hình form liên hệ")
    @PutMapping("/form")
    public ResponseEntity<ApiResponse<ContactDto.FormResponse>> upsertForm(
            @Valid @RequestBody ContactDto.FormRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(contactService.upsertForm(request)));
    }

    @Operation(summary = "Lấy cấu hình email gửi (SMTP)")
    @GetMapping("/mail/send")
    public ResponseEntity<ApiResponse<ContactDto.MailSendConfigResponse>> getMailSendConfig() {
        return ResponseEntity.ok(ResponseHelper.success(mailConfigService.getMailSendConfig()));
    }

    @Operation(summary = "Cập nhật cấu hình email gửi (SMTP)")
    @PutMapping("/mail/send")
    public ResponseEntity<ApiResponse<ContactDto.MailSendConfigResponse>> upsertMailSendConfig(
            @Valid @RequestBody ContactDto.MailSendConfigRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(mailConfigService.upsertMailSendConfig(request)));
    }

    @Operation(summary = "Lấy cấu hình email nhận (theo type)")
    @GetMapping("/mail/receive")
    public ResponseEntity<ApiResponse<ContactDto.MailReceiveConfigResponse>> getMailReceiveConfig(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(mailConfigService.getMailReceiveConfig(type)));
    }

    @Operation(summary = "Cập nhật cấu hình email nhận (theo type)")
    @PutMapping("/mail/receive")
    public ResponseEntity<ApiResponse<ContactDto.MailReceiveConfigResponse>> upsertMailReceiveConfig(
            @Valid @RequestBody ContactDto.MailReceiveConfigRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(mailConfigService.upsertMailReceiveConfig(request)));
    }
}
