package com.portfolio.module.educational;

import com.portfolio.module.educational.dto.EducationalDto;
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
@RequestMapping("/api/admin/educational")
@RequiredArgsConstructor
@Validated
@Tag(name = "Educational Admin", description = "Quản lý section Educational (type = 1) — cần Bearer JWT ADMIN")
public class EducationalAdminController {

    private final EducationalService educationalService;

    @Operation(summary = "Lấy cấu hình section Educational")
    @GetMapping("/section")
    public ResponseEntity<ApiResponse<EducationalDto.SectionConfigResponse>> getSection(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.getSection(type)));
    }

    @Operation(summary = "Cập nhật cấu hình section Educational")
    @PutMapping("/section")
    public ResponseEntity<ApiResponse<EducationalDto.SectionConfigResponse>> upsertSection(
            @Valid @RequestBody EducationalDto.SectionConfigRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.upsertSection(request)));
    }

    @Operation(summary = "Danh sách highlights (admin)")
    @GetMapping("/highlights")
    public ResponseEntity<ApiResponse<List<EducationalDto.HighlightResponse>>> listHighlights(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.listHighlights(type)));
    }

    @Operation(summary = "Tạo highlight")
    @PostMapping("/highlights")
    public ResponseEntity<ApiResponse<EducationalDto.HighlightResponse>> createHighlight(
            @Valid @RequestBody EducationalDto.HighlightCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(educationalService.createHighlight(request)));
    }

    @Operation(summary = "Cập nhật highlight")
    @PutMapping("/highlights/{id}")
    public ResponseEntity<ApiResponse<EducationalDto.HighlightResponse>> updateHighlight(
            @PathVariable UUID id,
            @Valid @RequestBody EducationalDto.HighlightUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.updateHighlight(id, request)));
    }

    @Operation(summary = "Xóa highlight (soft delete)")
    @DeleteMapping("/highlights/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHighlight(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        educationalService.deleteHighlight(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa highlight"));
    }

    @Operation(summary = "Bật/tắt highlight")
    @PatchMapping("/highlights/{id}/status")
    public ResponseEntity<ApiResponse<EducationalDto.HighlightResponse>> patchHighlightStatus(
            @PathVariable UUID id,
            @Valid @RequestBody EducationalDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.patchHighlightStatus(id, request)));
    }

    @Operation(summary = "Danh sách timeline (admin)")
    @GetMapping("/timeline")
    public ResponseEntity<ApiResponse<List<EducationalDto.TimelineResponse>>> listTimeline(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.listTimeline(type)));
    }

    @Operation(summary = "Tạo mục timeline")
    @PostMapping("/timeline")
    public ResponseEntity<ApiResponse<EducationalDto.TimelineResponse>> createTimeline(
            @Valid @RequestBody EducationalDto.TimelineCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(educationalService.createTimelineItem(request)));
    }

    @Operation(summary = "Cập nhật mục timeline")
    @PutMapping("/timeline/{id}")
    public ResponseEntity<ApiResponse<EducationalDto.TimelineResponse>> updateTimeline(
            @PathVariable UUID id,
            @Valid @RequestBody EducationalDto.TimelineUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.updateTimelineItem(id, request)));
    }

    @Operation(summary = "Xóa mục timeline (soft delete)")
    @DeleteMapping("/timeline/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTimeline(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        educationalService.deleteTimelineItem(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa mục timeline"));
    }

    @Operation(summary = "Bật/tắt mục timeline")
    @PatchMapping("/timeline/{id}/status")
    public ResponseEntity<ApiResponse<EducationalDto.TimelineResponse>> patchTimelineStatus(
            @PathVariable UUID id,
            @Valid @RequestBody EducationalDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.patchTimelineStatus(id, request)));
    }

    @Operation(summary = "Danh sách certificates (admin)")
    @GetMapping("/certificates")
    public ResponseEntity<ApiResponse<List<EducationalDto.CertificateResponse>>> listCertificates(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.listCertificates(type)));
    }

    @Operation(summary = "Tạo certificate")
    @PostMapping("/certificates")
    public ResponseEntity<ApiResponse<EducationalDto.CertificateResponse>> createCertificate(
            @Valid @RequestBody EducationalDto.CertificateCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(educationalService.createCertificate(request)));
    }

    @Operation(summary = "Cập nhật certificate")
    @PutMapping("/certificates/{id}")
    public ResponseEntity<ApiResponse<EducationalDto.CertificateResponse>> updateCertificate(
            @PathVariable UUID id,
            @Valid @RequestBody EducationalDto.CertificateUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.updateCertificate(id, request)));
    }

    @Operation(summary = "Xóa certificate (soft delete)")
    @DeleteMapping("/certificates/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCertificate(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        educationalService.deleteCertificate(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa certificate"));
    }

    @Operation(summary = "Bật/tắt certificate")
    @PatchMapping("/certificates/{id}/status")
    public ResponseEntity<ApiResponse<EducationalDto.CertificateResponse>> patchCertificateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody EducationalDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.patchCertificateStatus(id, request)));
    }

    @Operation(summary = "Danh sách future goals (admin)")
    @GetMapping("/future-goals")
    public ResponseEntity<ApiResponse<List<EducationalDto.FutureGoalResponse>>> listFutureGoals(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.listFutureGoals(type)));
    }

    @Operation(summary = "Tạo future goal")
    @PostMapping("/future-goals")
    public ResponseEntity<ApiResponse<EducationalDto.FutureGoalResponse>> createFutureGoal(
            @Valid @RequestBody EducationalDto.FutureGoalCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(educationalService.createFutureGoal(request)));
    }

    @Operation(summary = "Cập nhật future goal")
    @PutMapping("/future-goals/{id}")
    public ResponseEntity<ApiResponse<EducationalDto.FutureGoalResponse>> updateFutureGoal(
            @PathVariable UUID id,
            @Valid @RequestBody EducationalDto.FutureGoalUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.updateFutureGoal(id, request)));
    }

    @Operation(summary = "Xóa future goal (soft delete)")
    @DeleteMapping("/future-goals/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFutureGoal(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        educationalService.deleteFutureGoal(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa future goal"));
    }

    @Operation(summary = "Bật/tắt future goal")
    @PatchMapping("/future-goals/{id}/status")
    public ResponseEntity<ApiResponse<EducationalDto.FutureGoalResponse>> patchFutureGoalStatus(
            @PathVariable UUID id,
            @Valid @RequestBody EducationalDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.patchFutureGoalStatus(id, request)));
    }
}
