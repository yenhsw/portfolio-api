package com.portfolio.infrastructure.security;

import com.portfolio.module.auth.domain.AdminUser;
import com.portfolio.module.auth.domain.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        return adminUserRepository.findByEmailIgnoreCase(username)
            .map(AdminUserPrincipal::new)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    public UserDetails loadUserById(UUID id) {
        return adminUserRepository.findByIdAndDeletedFalse(id)
            .map(AdminUserPrincipal::new)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    public AdminUser loadEntityByEmail(String email) {
        return adminUserRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
