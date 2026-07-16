package com.portfolio.config;

import com.portfolio.module.contact.domain.ContactCtaConfig;
import com.portfolio.module.contact.domain.ContactCtaConfigRepository;
import com.portfolio.module.contact.domain.ContactFormSettings;
import com.portfolio.module.contact.domain.ContactFormSettingsRepository;
import com.portfolio.module.contact.domain.ContactInfoItem;
import com.portfolio.module.contact.domain.ContactInfoItemRepository;
import com.portfolio.module.contact.domain.ContactMailReceiveConfig;
import com.portfolio.module.contact.domain.ContactMailReceiveConfigRepository;
import com.portfolio.module.contact.domain.ContactMapConfig;
import com.portfolio.module.contact.domain.ContactMapConfigRepository;
import com.portfolio.module.contact.domain.ContactSectionConfig;
import com.portfolio.module.contact.domain.ContactSectionConfigRepository;
import com.portfolio.module.contact.domain.ContactSocialItem;
import com.portfolio.module.contact.domain.ContactSocialItemRepository;
import com.portfolio.module.educational.domain.EducationalCertificate;
import com.portfolio.module.educational.domain.EducationalCertificateRepository;
import com.portfolio.module.educational.domain.EducationalFutureGoal;
import com.portfolio.module.educational.domain.EducationalFutureGoalRepository;
import com.portfolio.module.educational.domain.EducationalHighlight;
import com.portfolio.module.educational.domain.EducationalHighlightRepository;
import com.portfolio.module.educational.domain.EducationalSectionConfig;
import com.portfolio.module.educational.domain.EducationalSectionConfigRepository;
import com.portfolio.module.educational.domain.EducationalTimelineItem;
import com.portfolio.module.educational.domain.EducationalTimelineRepository;
import com.portfolio.module.experience.domain.ExperienceSectionConfig;
import com.portfolio.module.experience.domain.ExperienceSectionConfigRepository;
import com.portfolio.module.experience.domain.ExperienceWorkItem;
import com.portfolio.module.experience.domain.ExperienceWorkItemRepository;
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
import com.portfolio.module.projects.domain.ProjectsFilter;
import com.portfolio.module.projects.domain.ProjectsFilterRepository;
import com.portfolio.module.projects.domain.ProjectsItem;
import com.portfolio.module.projects.domain.ProjectsItemRepository;
import com.portfolio.module.projects.domain.ProjectsSectionConfig;
import com.portfolio.module.projects.domain.ProjectsSectionConfigRepository;
import com.portfolio.module.skills.domain.SkillsCategory;
import com.portfolio.module.skills.domain.SkillsCategoryRepository;
import com.portfolio.module.skills.domain.SkillsItem;
import com.portfolio.module.skills.domain.SkillsItemRepository;
import com.portfolio.module.skills.domain.SkillsSectionConfig;
import com.portfolio.module.skills.domain.SkillsSectionConfigRepository;
import com.portfolio.module.skills.domain.SkillsStatistic;
import com.portfolio.module.skills.domain.SkillsStatisticRepository;
import com.portfolio.shared.base.AuditorContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class SectionType2DataSeeder {

    public static final int SECTION_TYPE = 2;

    private final HeroSectionConfigRepository heroSectionRepository;
    private final HeroAvatarRepository heroAvatarRepository;
    private final HeroButtonsRepository heroButtonsRepository;
    private final HeroTypingLineRepository heroTypingRepository;
    private final HeroSocialLinkRepository heroSocialRepository;
    private final EducationalSectionConfigRepository educationalSectionRepository;
    private final EducationalHighlightRepository educationalHighlightRepository;
    private final EducationalTimelineRepository educationalTimelineRepository;
    private final EducationalCertificateRepository educationalCertificateRepository;
    private final EducationalFutureGoalRepository educationalFutureGoalRepository;
    private final ExperienceSectionConfigRepository experienceSectionRepository;
    private final ExperienceWorkItemRepository experienceWorkItemRepository;
    private final SkillsSectionConfigRepository skillsSectionRepository;
    private final SkillsStatisticRepository skillsStatisticRepository;
    private final SkillsCategoryRepository skillsCategoryRepository;
    private final SkillsItemRepository skillsItemRepository;
    private final ProjectsSectionConfigRepository projectsSectionRepository;
    private final ProjectsFilterRepository projectsFilterRepository;
    private final ProjectsItemRepository projectsItemRepository;
    private final ContactSectionConfigRepository contactSectionRepository;
    private final ContactInfoItemRepository contactInfoRepository;
    private final ContactSocialItemRepository contactSocialRepository;
    private final ContactMapConfigRepository contactMapRepository;
    private final ContactCtaConfigRepository contactCtaRepository;
    private final ContactFormSettingsRepository contactFormRepository;
    private final ContactMailReceiveConfigRepository contactMailReceiveRepository;

    @Bean
    @Order(80)
    CommandLineRunner seedSectionType2Data() {
        return args -> {
            if (heroSectionRepository.existsBySectionTypeAndDeletedFalse(SECTION_TYPE)) {
                log.info("Section type {} data already seeded", SECTION_TYPE);
                return;
            }

            try {
                AuditorContext.setAuditor("system");
                seedHero();
                seedEducational();
                seedExperience();
                seedSkills();
                seedProjects();
                seedContact();
                log.info("Seeded sample data for section type {}", SECTION_TYPE);
            } finally {
                AuditorContext.clear();
            }
        };
    }

    private void seedHero() {
        int type = SECTION_TYPE;

        HeroSectionConfig section = new HeroSectionConfig();
        section.setSectionType(type);
        section.setGreeting("Hello, I am");
        section.setNameText("TYPE ");
        section.setNameAccent("TWO");
        section.setDescription("Sample Hero data for type 2 — use this record to test update APIs.");
        section.setTypingPrefix("| ");
        heroSectionRepository.save(section);

        HeroAvatar avatar = new HeroAvatar();
        avatar.setSectionType(type);
        avatar.setImageUrl("/assets/images/avatar-type2.jpg");
        avatar.setAlt("Type 2 Avatar");
        avatar.setFallbackInitials("T2");
        avatar.setIsActive(true);
        heroAvatarRepository.save(avatar);

        HeroButtons buttons = new HeroButtons();
        buttons.setSectionType(type);
        buttons.setContactLabel("Contact Type 2");
        buttons.setContactScrollTarget("contact");
        buttons.setContactVariant(HeroButtonVariant.outline);
        buttons.setContactBorderBeam(HeroButtonBorderBeam.cw);
        buttons.setContactEnabled(true);
        buttons.setCvLabel("Download CV");
        buttons.setCvUrl("/assets/cv/type2-cv.pdf");
        buttons.setCvVariant(HeroButtonVariant.glow);
        buttons.setCvBorderBeam(HeroButtonBorderBeam.contour);
        buttons.setCvEnabled(true);
        heroButtonsRepository.save(buttons);

        HeroTypingLine typing = new HeroTypingLine();
        typing.setSectionType(type);
        typing.setText("Type 2 Developer");
        typing.setSortOrder(1);
        typing.setIsActive(true);
        heroTypingRepository.save(typing);

        HeroSocialLink social = new HeroSocialLink();
        social.setSectionType(type);
        social.setName("GitHub");
        social.setIcon("https://cdn.jsdelivr.net/gh/devicons/devicon/icons/github/github-original.svg");
        social.setUrl("https://github.com/type2");
        social.setSortOrder(1);
        social.setIsActive(true);
        heroSocialRepository.save(social);
    }

    private void seedEducational() {
        int type = SECTION_TYPE;

        EducationalSectionConfig section = new EducationalSectionConfig();
        section.setSectionType(type);
        section.setSectionTag("Type 2 Path");
        section.setTitleAccent("EDUCATION");
        section.setTitleText("TYPE 2");
        section.setSubtitle("Sample educational section for type 2 testing.");
        section.setCertificatesDividerText("Certificates");
        section.setCertificatesSubTitle("Type 2 Certificates");
        section.setFutureGoalsDividerText("Goals");
        section.setFutureGoalsSubTitle("Type 2 Goals");
        educationalSectionRepository.save(section);

        EducationalHighlight highlight = new EducationalHighlight();
        highlight.setSectionType(type);
        highlight.setIcon("📚");
        highlight.setValueNumber(1);
        highlight.setValueSuffix("+");
        highlight.setLabel("Courses");
        highlight.setSortOrder(1);
        highlight.setIsActive(true);
        educationalHighlightRepository.save(highlight);

        EducationalTimelineItem timeline = new EducationalTimelineItem();
        timeline.setSectionType(type);
        timeline.setIcon("🎓");
        timeline.setInstitutionName("Type 2 University");
        timeline.setCourseName("Computer Science");
        timeline.setYear("2024");
        timeline.setDescription("Sample timeline item for type 2.");
        timeline.setTechnologies(List.of("Java", "Spring"));
        timeline.setSortOrder(1);
        timeline.setIsActive(true);
        educationalTimelineRepository.save(timeline);

        EducationalCertificate certificate = new EducationalCertificate();
        certificate.setSectionType(type);
        certificate.setIcon("🏆");
        certificate.setName("Type 2 Certificate");
        certificate.setProvider("Test Provider");
        certificate.setYear("2024");
        certificate.setBadge("Sample");
        certificate.setSortOrder(1);
        certificate.setIsActive(true);
        educationalCertificateRepository.save(certificate);

        EducationalFutureGoal goal = new EducationalFutureGoal();
        goal.setSectionType(type);
        goal.setIcon("🚀");
        goal.setTitle("Type 2 Goal");
        goal.setDescription("Sample future goal for type 2 testing.");
        goal.setSortOrder(1);
        goal.setIsActive(true);
        educationalFutureGoalRepository.save(goal);
    }

    private void seedExperience() {
        int type = SECTION_TYPE;

        ExperienceSectionConfig section = new ExperienceSectionConfig();
        section.setSectionType(type);
        section.setSectionTag("Type 2 Story");
        section.setTitleAccent("CAREER");
        section.setTitleText("TYPE 2");
        section.setSubtitle("Sample experience section for type 2 testing.");
        experienceSectionRepository.save(section);

        ExperienceWorkItem.TechnologyJson tech = new ExperienceWorkItem.TechnologyJson();
        tech.setName("Spring Boot");
        tech.setIcon("SB");

        ExperienceWorkItem.ResponsibilityJson resp = new ExperienceWorkItem.ResponsibilityJson();
        resp.setText("Build REST APIs for type 2 portfolio");
        resp.setIcon("API");

        ExperienceWorkItem.ProjectJson proj = new ExperienceWorkItem.ProjectJson();
        proj.setName("Type 2 Project");
        proj.setIcon("📦");

        ExperienceWorkItem.AchievementJson ach = new ExperienceWorkItem.AchievementJson();
        ach.setValue(1);
        ach.setSuffix("+");
        ach.setLabel("Year");
        ach.setIcon("⏰");

        ExperienceWorkItem item = new ExperienceWorkItem();
        item.setSectionType(type);
        item.setPosition("Type 2 Engineer");
        item.setPositionIcon("💻");
        item.setCompany("Type 2 Company");
        item.setPeriod("2024 - Present");
        item.setLocation("Ho Chi Minh City");
        item.setDescription("Sample work experience for type 2 testing.");
        item.setTechnologies(List.of(tech));
        item.setResponsibilities(List.of(resp));
        item.setProjects(List.of(proj));
        item.setAchievements(List.of(ach));
        item.setSortOrder(1);
        item.setIsActive(true);
        experienceWorkItemRepository.save(item);
    }

    private void seedSkills() {
        int type = SECTION_TYPE;

        SkillsSectionConfig section = new SkillsSectionConfig();
        section.setSectionType(type);
        section.setSectionTag("Type 2 Skills");
        section.setTitleAccent("TECH");
        section.setTitleText("TYPE 2");
        section.setSubtitle("Sample skills section for type 2 testing.");
        skillsSectionRepository.save(section);

        SkillsStatistic statistic = new SkillsStatistic();
        statistic.setSectionType(type);
        statistic.setValueNumber(5);
        statistic.setValueSuffix("+");
        statistic.setLabel("Skills");
        statistic.setSortOrder(1);
        statistic.setIsActive(true);
        skillsStatisticRepository.save(statistic);

        SkillsCategory category = new SkillsCategory();
        category.setSectionType(type);
        category.setName("Backend");
        category.setIcon("⚙️");
        category.setColor("#8b5cf6");
        category.setSortOrder(1);
        category.setIsActive(true);
        category = skillsCategoryRepository.save(category);

        SkillsItem skill = new SkillsItem();
        skill.setSectionType(type);
        skill.setCategoryId(category.getId());
        skill.setName("Spring Boot");
        skill.setLogo("https://cdn.jsdelivr.net/gh/devicons/devicon/icons/spring/spring-original.svg");
        skill.setLevel(80);
        skill.setSortOrder(1);
        skill.setIsActive(true);
        skillsItemRepository.save(skill);
    }

    private void seedProjects() {
        int type = SECTION_TYPE;

        ProjectsSectionConfig section = new ProjectsSectionConfig();
        section.setSectionType(type);
        section.setSectionTag("Type 2 Work");
        section.setTitleAccent("FEATURED");
        section.setTitleText("TYPE 2");
        section.setSubtitle("Sample projects section for type 2 testing.");
        projectsSectionRepository.save(section);

        ProjectsFilter filter = new ProjectsFilter();
        filter.setSectionType(type);
        filter.setFilterKey("all");
        filter.setLabel("All");
        filter.setSortOrder(1);
        filter.setIsActive(true);
        projectsFilterRepository.save(filter);

        ProjectsItem.TechnologyJson tech = new ProjectsItem.TechnologyJson();
        tech.setName("Spring Boot");
        tech.setCategory("backend");

        ProjectsItem.StatisticJson stat = new ProjectsItem.StatisticJson();
        stat.setLabel("APIs");
        stat.setValue("10+");
        stat.setIcon("🔗");

        ProjectsItem project = new ProjectsItem();
        project.setSectionType(type);
        project.setName("Type 2 Sample Project");
        project.setRole("Full Stack Developer");
        project.setDescription("Sample project for type 2 testing.");
        project.setLongDescription("Use this record to test project update APIs.");
        project.setTechnologies(List.of(tech));
        project.setStatus("completed");
        project.setIsFeatured(true);
        project.setImage("/assets/projects/type2.jpg");
        project.setDemoUrl("https://type2-demo.example.com");
        project.setGithubUrl("https://github.com/type2/sample");
        project.setStatistics(List.of(stat));
        project.setStartDate("Jan 2025");
        project.setEndDate("Present");
        project.setResponsibilities(List.of("Build APIs", "Write tests"));
        project.setFeatures(List.of("CRUD", "Auth"));
        project.setAchievements(List.of("Ready for update testing"));
        project.setTeamSize(1);
        project.setDuration("1 month");
        project.setSortOrder(1);
        project.setIsActive(true);
        projectsItemRepository.save(project);
    }

    private void seedContact() {
        int type = SECTION_TYPE;

        ContactSectionConfig section = new ContactSectionConfig();
        section.setSectionType(type);
        section.setSectionTag("Type 2 Contact");
        section.setTitleAccent("GET IN");
        section.setTitleText("TYPE 2 TOUCH");
        section.setSubtitle("Sample contact section for type 2 testing.");
        section.setInfoTitle("Contact Info");
        section.setFormTitle("Send Message");
        section.setSocialTitle("Social Links");
        contactSectionRepository.save(section);

        ContactInfoItem info = new ContactInfoItem();
        info.setSectionType(type);
        info.setLabel("Email");
        info.setValue("type2@example.com");
        info.setLink("mailto:type2@example.com");
        info.setIconSvg("<svg></svg>");
        info.setSortOrder(1);
        info.setIsActive(true);
        contactInfoRepository.save(info);

        ContactSocialItem social = new ContactSocialItem();
        social.setSectionType(type);
        social.setName("GitHub");
        social.setUrl("https://github.com/type2");
        social.setColor("#ffffff");
        social.setIconSvg("<svg></svg>");
        social.setSortOrder(1);
        social.setIsActive(true);
        contactSocialRepository.save(social);

        ContactMapConfig map = new ContactMapConfig();
        map.setSectionType(type);
        map.setIcon("📍");
        map.setText("Type 2 Location");
        map.setGoogleMapUrl("");
        map.setIsActive(true);
        contactMapRepository.save(map);

        ContactCtaConfig cta = new ContactCtaConfig();
        cta.setSectionType(type);
        cta.setTitle("Type 2 CTA");
        cta.setDescription("Sample CTA for type 2 testing.");
        cta.setPrimaryLabel("Hire Me");
        cta.setPrimaryLink("#contact");
        cta.setSecondaryLabel("Download CV");
        cta.setSecondaryLink("#");
        cta.setIsActive(true);
        contactCtaRepository.save(cta);

        ContactFormSettings form = new ContactFormSettings();
        form.setSectionType(type);
        form.setEnabled(true);
        form.setMessageMaxLength(500);
        form.setSuccessMessage("Type 2 message sent successfully!");
        contactFormRepository.save(form);

        ContactMailReceiveConfig receive = new ContactMailReceiveConfig();
        receive.setSectionType(type);
        receive.setNotificationEmail("type2-notify@example.com");
        contactMailReceiveRepository.save(receive);
    }
}
