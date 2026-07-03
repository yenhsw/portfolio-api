package com.portfolio.module.hero;

import com.portfolio.module.hero.domain.HeroAvatar;
import com.portfolio.module.hero.domain.HeroAvatarRepository;
import com.portfolio.module.hero.domain.HeroButtonBorderBeam;
import com.portfolio.module.hero.domain.HeroButtonVariant;
import com.portfolio.module.hero.domain.HeroButtons;
import com.portfolio.module.hero.domain.HeroButtonsRepository;
import com.portfolio.module.hero.domain.HeroSectionConfig;
import com.portfolio.module.hero.domain.HeroSectionConfigRepository;
import com.portfolio.module.hero.domain.HeroSocialLink;
import com.portfolio.module.hero.domain.HeroSocialLinkRepository;
import com.portfolio.module.hero.domain.HeroTypingLine;
import com.portfolio.module.hero.domain.HeroTypingLineRepository;
import com.portfolio.shared.base.AuditorContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class HeroDataSeeder {

    private final HeroSectionConfigRepository sectionRepository;
    private final HeroAvatarRepository avatarRepository;
    private final HeroButtonsRepository buttonsRepository;
    private final HeroTypingLineRepository typingRepository;
    private final HeroSocialLinkRepository socialRepository;

    @Bean
    @Order(20)
    CommandLineRunner seedHeroData() {
        return args -> {
            if (sectionRepository.existsBySectionTypeAndDeletedFalse(HeroConstants.SECTION_TYPE)) {
                log.info("Hero data already seeded");
                return;
            }

            try {
                AuditorContext.setAuditor("system");
                int type = HeroConstants.SECTION_TYPE;

                HeroSectionConfig section = new HeroSectionConfig();
                section.setSectionType(type);
                section.setGreeting("Xin chào, tôi là");
                section.setNameText("HOANG SY ");
                section.setNameAccent("YEN");
                section.setDescription(
                    "Chuyên gia phát triển Full Stack với 3+ năm kinh nghiệm. "
                        + "Đam mê xây dựng các ứng dụng web hiện đại, có khả năng mở rộng và dễ bảo trì. "
                        + "Thành thạo Angular, Spring Boot và PostgreSQL.");
                section.setTypingPrefix("| ");
                sectionRepository.save(section);

                HeroAvatar avatar = new HeroAvatar();
                avatar.setSectionType(type);
                avatar.setImageUrl("/assets/images/avatar.jpg");
                avatar.setAlt("Hoang Sy Yen");
                avatar.setFallbackInitials("YHS");
                avatar.setIsActive(true);
                avatarRepository.save(avatar);

                HeroButtons buttons = new HeroButtons();
                buttons.setSectionType(type);
                buttons.setContactLabel("Contact Me");
                buttons.setContactScrollTarget("contact");
                buttons.setContactVariant(HeroButtonVariant.outline);
                buttons.setContactBorderBeam(HeroButtonBorderBeam.cw);
                buttons.setContactEnabled(true);
                buttons.setCvLabel("Download CV");
                buttons.setCvUrl("/assets/cv/hoang-sy-yen-cv.pdf");
                buttons.setCvVariant(HeroButtonVariant.glow);
                buttons.setCvBorderBeam(HeroButtonBorderBeam.contour);
                buttons.setCvEnabled(true);
                buttonsRepository.save(buttons);

                saveTyping(type, "Software Engineer", 1);
                saveTyping(type, "Full Stack Developer", 2);
                saveTyping(type, "Backend Developer", 3);
                saveTyping(type, "Problem Solver", 4);
                saveTyping(type, "Tech Enthusiast", 5);

                saveSocial(type, "GitHub",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/github/github-original.svg",
                    "https://github.com", 1);
                saveSocial(type, "Facebook",
                    "https://upload.wikimedia.org/wikipedia/commons/0/05/Facebook_Logo_%282019%29.png",
                    "https://facebook.com", 2);
                saveSocial(type, "Instagram",
                    "https://upload.wikimedia.org/wikipedia/commons/a/a5/Instagram_icon.png",
                    "https://instagram.com", 3);
                saveSocial(type, "LinkedIn",
                    "https://upload.wikimedia.org/wikipedia/commons/c/ca/LinkedIn_logo_initials.png",
                    "https://linkedin.com", 4);

                log.info("Seeded Hero section data (type={})", type);
            } finally {
                AuditorContext.clear();
            }
        };
    }

    private void saveTyping(int type, String text, int sortOrder) {
        HeroTypingLine line = new HeroTypingLine();
        line.setSectionType(type);
        line.setText(text);
        line.setSortOrder(sortOrder);
        line.setIsActive(true);
        typingRepository.save(line);
    }

    private void saveSocial(int type, String name, String icon, String url, int sortOrder) {
        HeroSocialLink link = new HeroSocialLink();
        link.setSectionType(type);
        link.setName(name);
        link.setIcon(icon);
        link.setUrl(url);
        link.setSortOrder(sortOrder);
        link.setIsActive(true);
        socialRepository.save(link);
    }
}
