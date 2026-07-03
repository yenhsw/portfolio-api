package com.portfolio.module.skills;

import com.portfolio.module.skills.dto.SkillsDto;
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
@RequestMapping("/api/public/skills")
@RequiredArgsConstructor
@Tag(name = "Skills Public", description = "Dữ liệu Tech Stack cho trang Home (#skills) — không cần token")
public class SkillsPublicController {

    private final SkillsService skillsService;

    @Operation(summary = "Lấy dữ liệu Tech Stack tổng hợp (nested categories + skills, chỉ active)")
    @GetMapping
    public ResponseEntity<ApiResponse<SkillsDto.PublicAggregateResponse>> getPublicSkills(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(skillsService.getPublicAggregate(type)));
    }
}
