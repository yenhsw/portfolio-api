package com.portfolio.module.experience;

import com.portfolio.module.experience.dto.ExperienceDto;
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
@RequestMapping("/api/admin/experience")
@RequiredArgsConstructor
@Validated
@Tag(name = "Experience Admin", description = "Quản lý section Career Journey (type = 1) — cần Bearer JWT ADMIN")
public class ExperienceAdminController {

    private final ExperienceService experienceService;

    @Operation(summary = "Lấy cấu hình section Career Journey")
    @GetMapping("/section")
    public ResponseEntity<ApiResponse<ExperienceDto.SectionConfigResponse>> getSection(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(experienceService.getSection(type)));
    }

    @Operation(summary = "Cập nhật cấu hình section Career Journey")
    @PutMapping("/section")
    public ResponseEntity<ApiResponse<ExperienceDto.SectionConfigResponse>> upsertSection(
            @Valid @RequestBody ExperienceDto.SectionConfigRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(experienceService.upsertSection(request)));
    }

    @Operation(summary = "Danh sách kinh nghiệm làm việc (admin)")
    @GetMapping("/experiences")
    public ResponseEntity<ApiResponse<List<ExperienceDto.WorkExperienceResponse>>> listExperiences(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(experienceService.listExperiences(type)));
    }

    @Operation(summary = "Tạo kinh nghiệm làm việc")
    @PostMapping("/experiences")
    public ResponseEntity<ApiResponse<ExperienceDto.WorkExperienceResponse>> createExperience(
            @Valid @RequestBody ExperienceDto.WorkExperienceCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(experienceService.createExperience(request)));
    }

    @Operation(summary = "Cập nhật kinh nghiệm làm việc")
    @PutMapping("/experiences/{id}")
    public ResponseEntity<ApiResponse<ExperienceDto.WorkExperienceResponse>> updateExperience(
            @PathVariable UUID id,
            @Valid @RequestBody ExperienceDto.WorkExperienceUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(experienceService.updateExperience(id, request)));
    }

    @Operation(summary = "Xóa kinh nghiệm làm việc (soft delete)")
    @DeleteMapping("/experiences/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExperience(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        experienceService.deleteExperience(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa kinh nghiệm làm việc"));
    }

    @Operation(summary = "Bật/tắt kinh nghiệm làm việc")
    @PatchMapping("/experiences/{id}/status")
    public ResponseEntity<ApiResponse<ExperienceDto.WorkExperienceResponse>> patchExperienceStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ExperienceDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(experienceService.patchExperienceStatus(id, request)));
    }
}
