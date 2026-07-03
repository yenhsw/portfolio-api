package com.portfolio.module.projects;

import com.portfolio.module.projects.dto.ProjectsDto;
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
@RequestMapping("/api/public/projects")
@RequiredArgsConstructor
@Tag(name = "Projects Public", description = "Dữ liệu Featured Projects cho trang Home (#projects) — không cần token")
public class ProjectsPublicController {

    private final ProjectsService projectsService;

    @Operation(summary = "Lấy dữ liệu Featured Projects tổng hợp (chỉ item isActive = true)")
    @GetMapping
    public ResponseEntity<ApiResponse<ProjectsDto.PublicAggregateResponse>> getPublicProjects(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(projectsService.getPublicAggregate(type)));
    }
}
