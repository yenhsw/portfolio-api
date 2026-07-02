package com.portfolio.module.auth.dto;

import com.portfolio.module.auth.domain.AdminUser;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public AuthDto.UserResponse toUserResponse(AdminUser user) {
        return AuthDto.UserResponse.builder()
            .id(user.getId())
            .email(user.getEmail())
            .name(user.getName())
            .avatar(user.getAvatar())
            .role(user.getRole())
            .build();
    }
}
