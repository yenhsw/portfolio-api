package com.portfolio.module.projects;

import com.portfolio.module.projects.dto.ProjectsDto;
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
@RequestMapping("/api/admin/projects")
@RequiredArgsConstructor
@Validated
@Tag(name = "Projects Admin", description = "Quản lý section Featured Projects (type = 1) — cần Bearer JWT ADMIN")
public class ProjectsAdminController {

    private final ProjectsService projectsService;

    @Operation(summary = "Lấy cấu hình section Featured Projects")
    @GetMapping("/section")
    public ResponseEntity<ApiResponse<ProjectsDto.SectionConfigResponse>> getSection(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(projectsService.getSection(type)));
    }

    @Operation(summary = "Cập nhật cấu hình section Featured Projects")
    @PutMapping("/section")
    public ResponseEntity<ApiResponse<ProjectsDto.SectionConfigResponse>> upsertSection(
            @Valid @RequestBody ProjectsDto.SectionConfigRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(projectsService.upsertSection(request)));
    }

    @Operation(summary = "Danh sách bộ lọc (admin)")
    @GetMapping("/filters")
    public ResponseEntity<ApiResponse<List<ProjectsDto.FilterResponse>>> listFilters(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(projectsService.listFilters(type)));
    }

    @Operation(summary = "Tạo bộ lọc")
    @PostMapping("/filters")
    public ResponseEntity<ApiResponse<ProjectsDto.FilterResponse>> createFilter(
            @Valid @RequestBody ProjectsDto.FilterCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(projectsService.createFilter(request)));
    }

    @Operation(summary = "Cập nhật bộ lọc")
    @PutMapping("/filters/{id}")
    public ResponseEntity<ApiResponse<ProjectsDto.FilterResponse>> updateFilter(
            @PathVariable UUID id,
            @Valid @RequestBody ProjectsDto.FilterUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(projectsService.updateFilter(id, request)));
    }

    @Operation(summary = "Xóa bộ lọc (soft delete, không xóa key=all)")
    @DeleteMapping("/filters/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFilter(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        projectsService.deleteFilter(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa bộ lọc"));
    }

    @Operation(summary = "Bật/tắt bộ lọc")
    @PatchMapping("/filters/{id}/status")
    public ResponseEntity<ApiResponse<ProjectsDto.FilterResponse>> patchFilterStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ProjectsDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(projectsService.patchFilterStatus(id, request)));
    }

    @Operation(summary = "Danh sách dự án (admin, optional ?active=true)")
    @GetMapping("/projects")
    public ResponseEntity<ApiResponse<List<ProjectsDto.ProjectResponse>>> listProjects(
            @RequestParam("type") Integer type,
            @RequestParam(value = "active", required = false) Boolean active) {
        return ResponseEntity.ok(ResponseHelper.success(projectsService.listProjects(type, active)));
    }

    @Operation(summary = "Tạo dự án")
    @PostMapping("/projects")
    public ResponseEntity<ApiResponse<ProjectsDto.ProjectResponse>> createProject(
            @Valid @RequestBody ProjectsDto.ProjectCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseHelper.success(projectsService.createProject(request)));
    }

    @Operation(summary = "Cập nhật dự án")
    @PutMapping("/projects/{id}")
    public ResponseEntity<ApiResponse<ProjectsDto.ProjectResponse>> updateProject(
            @PathVariable UUID id,
            @Valid @RequestBody ProjectsDto.ProjectUpdateRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(projectsService.updateProject(id, request)));
    }

    @Operation(summary = "Xóa dự án (soft delete)")
    @DeleteMapping("/projects/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(
            @PathVariable UUID id,
            @RequestParam("type") Integer type) {
        projectsService.deleteProject(id, type);
        return ResponseEntity.ok(ResponseHelper.success("Đã xóa dự án"));
    }

    @Operation(summary = "Bật/tắt dự án")
    @PatchMapping("/projects/{id}/status")
    public ResponseEntity<ApiResponse<ProjectsDto.ProjectResponse>> patchProjectStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ProjectsDto.StatusRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(projectsService.patchProjectStatus(id, request)));
    }

    @Operation(summary = "Bật/tắt featured dự án")
    @PatchMapping("/projects/{id}/featured")
    public ResponseEntity<ApiResponse<ProjectsDto.ProjectResponse>> patchProjectFeatured(
            @PathVariable UUID id,
            @Valid @RequestBody ProjectsDto.FeaturedRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(projectsService.patchProjectFeatured(id, request)));
    }
}
