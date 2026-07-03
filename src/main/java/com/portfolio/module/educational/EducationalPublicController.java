package com.portfolio.module.educational;

import com.portfolio.module.educational.dto.EducationalDto;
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
@RequestMapping("/api/public/educational")
@RequiredArgsConstructor
@Tag(name = "Educational Public", description = "Dữ liệu Educational cho trang Home (#career) — không cần token")
public class EducationalPublicController {

    private final EducationalService educationalService;

    @Operation(summary = "Lấy dữ liệu Educational tổng hợp (chỉ item isActive = true)")
    @GetMapping
    public ResponseEntity<ApiResponse<EducationalDto.PublicAggregateResponse>> getPublicEducational(
            @RequestParam("type") Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(educationalService.getPublicAggregate(type)));
    }
}
