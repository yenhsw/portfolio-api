package com.portfolio.module.experience;

import com.portfolio.module.experience.dto.ExperienceDto;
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
@RequestMapping("/api/public/experience")
@RequiredArgsConstructor
@Tag(name = "Experience Public", description = "Dữ liệu Career Journey cho trang Home (#experience) — không cần token")
public class ExperiencePublicController {

    private final ExperienceService experienceService;

    @Operation(summary = "Lấy dữ liệu Career Journey tổng hợp (chỉ item isActive = true, không trả isActive)")
    @GetMapping
    public ResponseEntity<ApiResponse<ExperienceDto.PublicAggregateResponse>> getPublicExperience(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(experienceService.getPublicAggregate(type)));
    }
}
