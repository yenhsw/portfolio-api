package com.portfolio.module.skills;

import com.portfolio.module.skills.dto.SkillsDto;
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
@RequestMapping("/api/admin/skills")
@RequiredArgsConstructor
@Validated
@Tag(name = "Skills Admin", description = "Quản lý section Tech Stack (type = 1) — cần Bearer JWT ADMIN")
public class SkillsAdminController {

    private final SkillsService skillsService;

    @Operation(summary = "Lấy cấu hình section Tech Stack")
    @GetMapping("/section")
    public ResponseEntity<ApiResponse<SkillsDto.SectionConfigResponse>> getSection(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.getSection(type)));
    }

    @Operation(summary = "Cập nhật cấu hình section Tech Stack")
    @PutMapping("/section")
    public ResponseEntity<ApiResponse<SkillsDto.SectionConfigResponse>> upsertSection(
            @Valid @RequestBody SkillsDto.SectionConfigRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.upsertSection(request)));
    }

    @Operation(summary = "Danh sách thống kê (admin)")
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<List<SkillsDto.StatisticResponse>>> listStatistics(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.listStatistics(type)));
    }

    @Operation(summary = "Tạo thống kê")
    @PostMapping("/statistics")
    public ResponseEntity<ApiResponse<SkillsDto.StatisticResponse>> createStatistic(
            @Valid @RequestBody SkillsDto.StatisticCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(skillsService.createStatistic(request)));
    }

    @Operation(summary = "Cập nhật thống kê")
    @PutMapping("/statistics/{id}")
    public ResponseEntity<ApiResponse<SkillsDto.StatisticResponse>> updateStatistic(
            @PathVariable UUID id,
            @Valid @RequestBody SkillsDto.StatisticUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.updateStatistic(id, request)));
    }

    @Operation(summary = "Xóa thống kê (soft delete)")
    @DeleteMapping("/statistics/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStatistic(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        skillsService.deleteStatistic(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa thống kê"));
    }

    @Operation(summary = "Bật/tắt thống kê")
    @PatchMapping("/statistics/{id}/status")
    public ResponseEntity<ApiResponse<SkillsDto.StatisticResponse>> patchStatisticStatus(
            @PathVariable UUID id,
            @Valid @RequestBody SkillsDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.patchStatisticStatus(id, request)));
    }

    @Operation(summary = "Danh sách danh mục (admin)")
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<SkillsDto.CategoryResponse>>> listCategories(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.listCategories(type)));
    }

    @Operation(summary = "Tạo danh mục")
    @PostMapping("/categories")
    public ResponseEntity<ApiResponse<SkillsDto.CategoryResponse>> createCategory(
            @Valid @RequestBody SkillsDto.CategoryCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(skillsService.createCategory(request)));
    }

    @Operation(summary = "Cập nhật danh mục")
    @PutMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<SkillsDto.CategoryResponse>> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody SkillsDto.CategoryUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.updateCategory(id, request)));
    }

    @Operation(summary = "Xóa danh mục (soft delete, cascade xóa skills)")
    @DeleteMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        skillsService.deleteCategory(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa danh mục và các kỹ năng liên quan"));
    }

    @Operation(summary = "Bật/tắt danh mục")
    @PatchMapping("/categories/{id}/status")
    public ResponseEntity<ApiResponse<SkillsDto.CategoryResponse>> patchCategoryStatus(
            @PathVariable UUID id,
            @Valid @RequestBody SkillsDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.patchCategoryStatus(id, request)));
    }

    @Operation(summary = "Danh sách kỹ năng (admin)")
    @GetMapping("/skills")
    public ResponseEntity<ApiResponse<List<SkillsDto.SkillResponse>>> listSkills(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.listSkills(type)));
    }

    @Operation(summary = "Tạo kỹ năng")
    @PostMapping("/skills")
    public ResponseEntity<ApiResponse<SkillsDto.SkillResponse>> createSkill(
            @Valid @RequestBody SkillsDto.SkillCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(skillsService.createSkill(request)));
    }

    @Operation(summary = "Cập nhật kỹ năng")
    @PutMapping("/skills/{id}")
    public ResponseEntity<ApiResponse<SkillsDto.SkillResponse>> updateSkill(
            @PathVariable UUID id,
            @Valid @RequestBody SkillsDto.SkillUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.updateSkill(id, request)));
    }

    @Operation(summary = "Xóa kỹ năng (soft delete)")
    @DeleteMapping("/skills/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSkill(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        skillsService.deleteSkill(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa kỹ năng"));
    }

    @Operation(summary = "Bật/tắt kỹ năng")
    @PatchMapping("/skills/{id}/status")
    public ResponseEntity<ApiResponse<SkillsDto.SkillResponse>> patchSkillStatus(
            @PathVariable UUID id,
            @Valid @RequestBody SkillsDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.patchSkillStatus(id, request)));
    }
}
