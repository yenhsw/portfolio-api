package com.portfolio.module.contact;

import com.portfolio.module.contact.domain.ContactCtaConfig;
import com.portfolio.module.contact.domain.ContactCtaConfigRepository;
import com.portfolio.module.contact.domain.ContactFormSettings;
import com.portfolio.module.contact.domain.ContactFormSettingsRepository;
import com.portfolio.module.contact.domain.ContactInfoItem;
import com.portfolio.module.contact.domain.ContactInfoItemRepository;
import com.portfolio.module.contact.domain.ContactMailReceiveConfig;
import com.portfolio.module.contact.domain.ContactMailReceiveConfigRepository;
import com.portfolio.module.contact.domain.ContactMailSendConfig;
import com.portfolio.module.contact.domain.ContactMailSendConfigRepository;
import com.portfolio.module.contact.domain.ContactMapConfig;
import com.portfolio.module.contact.domain.ContactMapConfigRepository;
import com.portfolio.module.contact.domain.ContactSectionConfig;
import com.portfolio.module.contact.domain.ContactSectionConfigRepository;
import com.portfolio.module.contact.domain.ContactSocialItem;
import com.portfolio.module.contact.domain.ContactSocialItemRepository;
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
public class ContactDataSeeder {

    private static final String SVG_EMAIL =
        "<svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\">"
            + "<path d=\"M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z\"/>"
            + "<polyline points=\"22,6 12,13 2,6\"/></svg>";
    private static final String SVG_PHONE =
        "<svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\">"
            + "<path d=\"M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.12.96.36 1.9.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.91.34 1.85.58 2.81.7A2 2 0 0 1 22 16.92z\"/></svg>";
    private static final String SVG_LOCATION =
        "<svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\">"
            + "<path d=\"M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z\"/><circle cx=\"12\" cy=\"10\" r=\"3\"/></svg>";
    private static final String SVG_GLOBE =
        "<svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\">"
            + "<circle cx=\"12\" cy=\"12\" r=\"10\"/><line x1=\"2\" y1=\"12\" x2=\"22\" y2=\"12\"/>"
            + "<path d=\"M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z\"/></svg>";
    private static final String SVG_GITHUB =
        "<svg viewBox=\"0 0 24 24\" fill=\"currentColor\"><path d=\"M12 0C5.37 0 0 5.373 0 12c0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z\"/></svg>";
    private static final String SVG_LINKEDIN =
        "<svg viewBox=\"0 0 24 24\" fill=\"currentColor\"><path d=\"M20.447 20.452h-3.554v-5.569c0-1.328-.027-3.037-1.852-3.037-1.853 0-2.136 1.445-2.136 2.939v5.667H9.351V9h3.414v1.561h.046c.477-.9 1.637-1.85 3.37-1.85 3.601 0 4.267 2.37 4.267 5.455v6.286zM5.337 7.433c-1.144 0-2.063-.926-2.063-2.065 0-1.138.92-2.063 2.063-2.063 1.14 0 2.064.925 2.064 2.063 0 1.139-.925 2.065-2.064 2.065zm1.782 13.019H3.555V9h3.564v11.452zM22.225 0H1.771C.792 0 0 .774 0 1.729v20.542C0 23.227.792 24 1.771 24h20.451C23.2 24 24 23.227 24 22.271V1.729C24 .774 23.2 0 22.222 0h.003z\"/></svg>";
    private static final String SVG_FACEBOOK =
        "<svg viewBox=\"0 0 24 24\" fill=\"currentColor\"><path d=\"M24 12.073c0-6.627-5.373-12-12-12S0 5.446 0 12.073c0 5.99 4.388 10.954 10.125 11.854v-8.385H7.078v-3.47h3.047V9.43c0-3.007 1.792-4.669 4.533-4.669 1.312 0 2.686.235 2.686.235v2.953H15.83c-1.491 0-1.956.925-1.956 1.874v2.25h3.328l-.532 3.47h-2.796v8.385C19.612 23.027 24 18.062 24 12.073z\"/></svg>";

    private final ContactSectionConfigRepository sectionRepository;
    private final ContactInfoItemRepository infoRepository;
    private final ContactSocialItemRepository socialRepository;
    private final ContactMapConfigRepository mapRepository;
    private final ContactCtaConfigRepository ctaRepository;
    private final ContactFormSettingsRepository formRepository;
    private final ContactMailSendConfigRepository mailSendConfigRepository;
    private final ContactMailReceiveConfigRepository mailReceiveConfigRepository;

    @Bean
    @Order(70)
    CommandLineRunner seedContactData() {
        return args -> {
            int type = ContactConstants.SECTION_TYPE;
            if (sectionRepository.existsBySectionTypeAndDeletedFalse(type)) {
                seedMailConfigsIfMissing(type);
                log.info("Contact data already seeded");
                return;
            }

            try {
                AuditorContext.setAuditor("system");

                ContactSectionConfig section = new ContactSectionConfig();
                section.setSectionType(type);
                section.setSectionTag("Get In Touch");
                section.setTitleAccent("LET'S BUILD");
                section.setTitleText("SOMETHING AMAZING");
                section.setSubtitle(
                    "Feel free to contact me anytime. I'm always open to discussing new projects, creative ideas, or opportunities to be part of your visions.");
                section.setInfoTitle("Contact Information");
                section.setFormTitle("Send Me a Message");
                section.setSocialTitle("Connect With Me");
                sectionRepository.save(section);

                saveInfo(type, "Email", "yenhs.dev@gmail.com", "mailto:yenhs.dev@gmail.com", SVG_EMAIL, 1);
                saveInfo(type, "Phone", "+84 123 456 789", "tel:+84123456789", SVG_PHONE, 2);
                saveInfo(type, "Location", "Ho Chi Minh City, Vietnam", "", SVG_LOCATION, 3);
                saveInfo(type, "Portfolio", "yenhs.dev", "https://yenhs.dev", SVG_GLOBE, 4);

                saveSocial(type, "GitHub", "https://github.com/yenhs", "#ffffff", SVG_GITHUB, 1);
                saveSocial(type, "LinkedIn", "https://linkedin.com/in/yenhs", "#0077b5", SVG_LINKEDIN, 2);
                saveSocial(type, "Facebook", "https://facebook.com/yenhs", "#1877f2", SVG_FACEBOOK, 3);
                saveSocial(type, "Email", "mailto:yenhs.dev@gmail.com", "#ea4335", SVG_EMAIL, 4);

                ContactMapConfig map = new ContactMapConfig();
                map.setSectionType(type);
                map.setIcon("📍");
                map.setText("Ho Chi Minh City, Vietnam");
                map.setGoogleMapUrl("");
                map.setIsActive(true);
                mapRepository.save(map);

                ContactCtaConfig cta = new ContactCtaConfig();
                cta.setSectionType(type);
                cta.setTitle("Let's Build Something Together");
                cta.setDescription(
                    "I'm passionate about creating exceptional digital experiences. Let's collaborate and bring your ideas to life.");
                cta.setPrimaryLabel("Hire Me");
                cta.setPrimaryLink("#contact");
                cta.setSecondaryLabel("Download CV");
                cta.setSecondaryLink("#");
                cta.setIsActive(true);
                ctaRepository.save(cta);

                ContactFormSettings form = new ContactFormSettings();
                form.setSectionType(type);
                form.setEnabled(true);
                form.setMessageMaxLength(500);
                form.setSuccessMessage("Your message has been sent successfully!");
                formRepository.save(form);

                seedMailConfigs(type);

                log.info("Seeded Contact section data (type={})", type);
            } finally {
                AuditorContext.clear();
            }
        };
    }

    private void seedMailConfigsIfMissing(int type) {
        try {
            AuditorContext.setAuditor("system");
            if (mailSendConfigRepository.findFirstByDeletedFalse().isEmpty()) {
                seedMailSendConfig();
                log.info("Seeded missing Contact mail send config");
            }
            if (mailReceiveConfigRepository.findBySectionTypeAndDeletedFalse(type).isEmpty()) {
                seedMailReceiveConfig(type);
                log.info("Seeded missing Contact mail receive config (type={})", type);
            }
        } finally {
            AuditorContext.clear();
        }
    }

    private void seedMailConfigs(int type) {
        seedMailSendConfig();
        seedMailReceiveConfig(type);
    }

    private void seedMailSendConfig() {
        ContactMailSendConfig send = new ContactMailSendConfig();
        send.setEnabled(true);
        send.setSmtpHost("smtp.gmail.com");
        send.setSmtpPort(587);
        send.setSmtpUsername("hoangsyyen123@gmail.com");
        send.setSmtpPassword("cvgdjtssjtvxepge");
        send.setFromEmail("hoangsyyen123@gmail.com");
        send.setSubjectPrefix("[Portfolio Contact]");
        send.setDefaultEncoding("UTF-8");
        send.setSmtpAuth(true);
        send.setStartTlsEnable(true);
        mailSendConfigRepository.save(send);
    }

    private void seedMailReceiveConfig(int type) {
        ContactMailReceiveConfig receive = new ContactMailReceiveConfig();
        receive.setSectionType(type);
        receive.setNotificationEmail("yenhs203@gmail.com");
        mailReceiveConfigRepository.save(receive);
    }

    private void saveInfo(int type, String label, String value, String link, String iconSvg, int sortOrder) {
        ContactInfoItem item = new ContactInfoItem();
        item.setSectionType(type);
        item.setLabel(label);
        item.setValue(value);
        item.setLink(link);
        item.setIconSvg(iconSvg);
        item.setSortOrder(sortOrder);
        item.setIsActive(true);
        infoRepository.save(item);
    }

    private void saveSocial(int type, String name, String url, String color, String iconSvg, int sortOrder) {
        ContactSocialItem item = new ContactSocialItem();
        item.setSectionType(type);
        item.setName(name);
        item.setUrl(url);
        item.setColor(color);
        item.setIconSvg(iconSvg);
        item.setSortOrder(sortOrder);
        item.setIsActive(true);
        socialRepository.save(item);
    }
}
