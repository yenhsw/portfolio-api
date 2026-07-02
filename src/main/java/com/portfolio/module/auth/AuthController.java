package com.portfolio.module.auth;

import com.portfolio.module.auth.dto.AuthDto;
import com.portfolio.shared.response.ApiResponse;
import com.portfolio.shared.response.ResponseHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
@Tag(name = "Auth", description = "Xác thực Admin — đăng nhập, đăng xuất, làm mới token, thông tin tài khoản")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Đăng nhập Admin")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDto.LoginResponse>> login(
            @Valid @RequestBody AuthDto.LoginRequest request,
            HttpServletRequest httpRequest) {
        String clientKey = resolveClientKey(httpRequest);
        AuthDto.LoginResponse response = authService.login(request, clientKey);
        return ResponseEntity.ok(ResponseHelper.successMsgData("Đăng nhập thành công", response));
    }

    @Operation(summary = "Đăng xuất Admin")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestBody(required = false) AuthDto.LogoutRequest request) {
        authService.logout(request);
        return ResponseEntity.ok(ResponseHelper.success("Đã đăng xuất"));
    }

    @Operation(summary = "Làm mới access token")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthDto.RefreshResponse>> refresh(
            @Valid @RequestBody AuthDto.RefreshRequest request) {
        AuthDto.RefreshResponse response = authService.refresh(request);
        return ResponseEntity.ok(ResponseHelper.success(response));
    }

    @Operation(summary = "Lấy thông tin admin hiện tại")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthDto.UserResponse>> me() {
        return ResponseEntity.ok(ResponseHelper.success(authService.me()));
    }

    private static String resolveClientKey(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
