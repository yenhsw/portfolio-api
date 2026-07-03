package com.portfolio.module.hero;

import com.portfolio.module.hero.dto.HeroDto;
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
@RequestMapping("/api/public/hero")
@RequiredArgsConstructor
@Tag(name = "Hero Public", description = "Dữ liệu Hero cho trang Home — không cần token")
public class HeroPublicController {

    private final HeroService heroService;

    @Operation(summary = "Lấy dữ liệu Hero tổng hợp (chỉ item isActive = true)")
    @GetMapping
    public ResponseEntity<ApiResponse<HeroDto.PublicAggregateResponse>> getPublicHero(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(heroService.getPublicAggregate(type)));
    }
}
