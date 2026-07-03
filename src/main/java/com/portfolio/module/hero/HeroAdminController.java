package com.portfolio.module.hero;

import com.portfolio.module.hero.dto.HeroDto;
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
@RequestMapping("/api/admin/hero")
@RequiredArgsConstructor
@Validated
@Tag(name = "Hero Admin", description = "Quản lý section Hero (type = 1) — cần Bearer JWT ADMIN")
public class HeroAdminController {

    private final HeroService heroService;

    @Operation(summary = "Lấy cấu hình section Hero")
    @GetMapping("/section")
    public ResponseEntity<ApiResponse<HeroDto.SectionConfigResponse>> getSection(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.getSection(type)));
    }

    @Operation(summary = "Cập nhật cấu hình section Hero")
    @PutMapping("/section")
    public ResponseEntity<ApiResponse<HeroDto.SectionConfigResponse>> upsertSection(
            @Valid @RequestBody HeroDto.SectionConfigRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.upsertSection(request)));
    }

    @Operation(summary = "Lấy cấu hình avatar Hero")
    @GetMapping("/avatar")
    public ResponseEntity<ApiResponse<HeroDto.AvatarResponse>> getAvatar(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.getAvatar(type)));
    }

    @Operation(summary = "Cập nhật avatar Hero")
    @PutMapping("/avatar")
    public ResponseEntity<ApiResponse<HeroDto.AvatarResponse>> upsertAvatar(
            @Valid @RequestBody HeroDto.AvatarRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.upsertAvatar(request)));
    }

    @Operation(summary = "Lấy cấu hình nút hành động Hero")
    @GetMapping("/buttons")
    public ResponseEntity<ApiResponse<HeroDto.ButtonsResponse>> getButtons(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.getButtons(type)));
    }

    @Operation(summary = "Cập nhật nút hành động Hero")
    @PutMapping("/buttons")
    public ResponseEntity<ApiResponse<HeroDto.ButtonsResponse>> upsertButtons(
            @Valid @RequestBody HeroDto.ButtonsRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.upsertButtons(request)));
    }

    @Operation(summary = "Danh sách typing lines (admin)")
    @GetMapping("/typing")
    public ResponseEntity<ApiResponse<List<HeroDto.TypingLineResponse>>> listTyping(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.listTypingLines(type)));
    }

    @Operation(summary = "Tạo typing line")
    @PostMapping("/typing")
    public ResponseEntity<ApiResponse<HeroDto.TypingLineResponse>> createTyping(
            @Valid @RequestBody HeroDto.TypingLineCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(heroService.createTypingLine(request)));
    }

    @Operation(summary = "Cập nhật typing line")
    @PutMapping("/typing/{id}")
    public ResponseEntity<ApiResponse<HeroDto.TypingLineResponse>> updateTyping(
            @PathVariable UUID id,
            @Valid @RequestBody HeroDto.TypingLineUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.updateTypingLine(id, request)));
    }

    @Operation(summary = "Xóa typing line (soft delete)")
    @DeleteMapping("/typing/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTyping(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        heroService.deleteTypingLine(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa typing line"));
    }

    @Operation(summary = "Bật/tắt typing line")
    @PatchMapping("/typing/{id}/status")
    public ResponseEntity<ApiResponse<HeroDto.TypingLineResponse>> patchTypingStatus(
            @PathVariable UUID id,
            @Valid @RequestBody HeroDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.patchTypingLineStatus(id, request)));
    }

    @Operation(summary = "Danh sách social links (admin)")
    @GetMapping("/social")
    public ResponseEntity<ApiResponse<List<HeroDto.SocialLinkResponse>>> listSocial(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.listSocialLinks(type)));
    }

    @Operation(summary = "Tạo social link")
    @PostMapping("/social")
    public ResponseEntity<ApiResponse<HeroDto.SocialLinkResponse>> createSocial(
            @Valid @RequestBody HeroDto.SocialLinkCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(heroService.createSocialLink(request)));
    }

    @Operation(summary = "Cập nhật social link")
    @PutMapping("/social/{id}")
    public ResponseEntity<ApiResponse<HeroDto.SocialLinkResponse>> updateSocial(
            @PathVariable UUID id,
            @Valid @RequestBody HeroDto.SocialLinkUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.updateSocialLink(id, request)));
    }

    @Operation(summary = "Xóa social link (soft delete)")
    @DeleteMapping("/social/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSocial(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        heroService.deleteSocialLink(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa social link"));
    }

    @Operation(summary = "Bật/tắt social link")
    @PatchMapping("/social/{id}/status")
    public ResponseEntity<ApiResponse<HeroDto.SocialLinkResponse>> patchSocialStatus(
            @PathVariable UUID id,
            @Valid @RequestBody HeroDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.patchSocialLinkStatus(id, request)));
    }
}
