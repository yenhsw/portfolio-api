package com.portfolio.config;

import com.portfolio.module.auth.domain.AdminRole;
import com.portfolio.module.auth.domain.AdminUser;
import com.portfolio.module.auth.domain.AdminUserRepository;
import com.portfolio.shared.base.AuditorContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class AdminUserSeeder {

    private final AdminUserRepository adminUserRepository;
    private final AdminSeedProperties adminSeedProperties;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedAdminUser() {
        return args -> {
            if (!adminSeedProperties.isSeedEnabled()) {
                return;
            }

            String email = adminSeedProperties.getSeedEmail();
            String password = adminSeedProperties.getSeedPassword();

            if (email == null || email.isBlank() || password == null || password.isBlank()) {
                log.warn("Admin seed skipped: seed-email or seed-password is empty");
                return;
            }

            if (adminUserRepository.existsByEmailIgnoreCase(email)) {
                log.info("Admin user already exists: {}", email);
                return;
            }

            try {
                AuditorContext.setAuditor("system");

                AdminUser admin = new AdminUser();
                admin.setEmail(email.trim().toLowerCase());
                admin.setPasswordHash(passwordEncoder.encode(password));
                admin.setName(adminSeedProperties.getSeedName());
                admin.setAvatar(adminSeedProperties.getSeedAvatar());
                admin.setRole(AdminRole.ADMIN);
                admin.setIsActive(true);

                adminUserRepository.save(admin);
                log.info("Seeded admin user: {}", email);
            } finally {
                AuditorContext.clear();
            }
        };
    }
}
