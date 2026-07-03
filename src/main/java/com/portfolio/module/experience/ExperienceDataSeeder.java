package com.portfolio.module.experience;

import com.portfolio.module.experience.domain.ExperienceSectionConfig;
import com.portfolio.module.experience.domain.ExperienceSectionConfigRepository;
import com.portfolio.module.experience.domain.ExperienceWorkItem;
import com.portfolio.module.experience.domain.ExperienceWorkItemRepository;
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
public class ExperienceDataSeeder {

    private final ExperienceSectionConfigRepository sectionRepository;
    private final ExperienceWorkItemRepository workItemRepository;

    @Bean
    @Order(40)
    CommandLineRunner seedExperienceData() {
        return args -> {
            if (sectionRepository.existsBySectionTypeAndDeletedFalse(ExperienceConstants.SECTION_TYPE)) {
                log.info("Experience data already seeded");
                return;
            }

            try {
                AuditorContext.setAuditor("system");
                int type = ExperienceConstants.SECTION_TYPE;

                ExperienceSectionConfig section = new ExperienceSectionConfig();
                section.setSectionType(type);
                section.setSectionTag("My Story");
                section.setTitleAccent("CAREER");
                section.setTitleText("JOURNEY");
                section.setSubtitle(
                    "My Professional Experience - Building impactful solutions and growing as a Software Engineer.");
                sectionRepository.save(section);

                saveWorkItem(type, "Software Engineer", "💻", "DTMED", "2025 - Present",
                    "Ho Chi Minh City",
                    "Phát triển và bảo trì hệ thống thông tin bệnh viện, xây dựng RESTful APIs và giao diện người dùng hiện đại.",
                    List.of(
                        tech("Angular", "A"), tech("Spring Boot", "SB"), tech("Java", "J"),
                        tech("PostgreSQL", "PG"), tech("Docker", "Dk")),
                    List.of(
                        resp("Phát triển RESTful API với Spring Boot", "API"),
                        resp("Xây dựng giao diện Angular cho hệ thống", "UI"),
                        resp("Thiết kế và tối ưu database PostgreSQL", "DB"),
                        resp("Triển khai ứng dụng với Docker", "DevOps"),
                        resp("Performance optimization và bug fixing", "Perf")),
                    List.of(
                        proj("Hospital Information System", "🏥"),
                        proj("Medical Dashboard", "📊"),
                        proj("Revenue Report", "💰"),
                        proj("Inventory Management", "📦")),
                    List.of(
                        ach(50, "+", "REST APIs", "🔗"),
                        ach(30, "+", "Database Tables", "🗄️"),
                        ach(10, "+", "Modules", "📦")),
                    1);

                saveWorkItem(type, "Backend Developer", "⚙️", "Tech Solutions", "2024 - 2025",
                    "Ho Chi Minh City",
                    "Phát triển backend cho các ứng dụng doanh nghiệp, xây dựng microservices và API gateway.",
                    List.of(
                        tech("Java", "J"), tech("Spring Boot", "SB"), tech("Oracle", "Or"),
                        tech("RabbitMQ", "MQ"), tech("Redis", "Rd")),
                    List.of(
                        resp("Phát triển microservices architecture", "MS"),
                        resp("Xây dựng API Gateway", "Gateway"),
                        resp("Implement message queue với RabbitMQ", "MQ"),
                        resp("Caching với Redis", "Cache"),
                        resp("Code review và mentoring junior", "Mentor")),
                    List.of(
                        proj("E-Commerce Platform", "🛒"),
                        proj("Customer Care System", "📞"),
                        proj("Order Management", "📋")),
                    List.of(
                        ach(20, "+", "Microservices", "🔧"),
                        ach(100, "+", "API Endpoints", "🔗")),
                    2);

                saveWorkItem(type, "Frontend Developer", "🎨", "Digital Agency", "2023 - 2024",
                    "Ho Chi Minh City",
                    "Phát triển giao diện người dùng cho các website và ứng dụng web, tập trung vào UX và performance.",
                    List.of(
                        tech("Angular", "A"), tech("TypeScript", "TS"), tech("SCSS", "SC"), tech("RxJS", "Rx")),
                    List.of(
                        resp("Phát triển SPA với Angular", "Angular"),
                        resp("Implement reactive programming với RxJS", "RxJS"),
                        resp("Responsive design và cross-browser testing", "Responsive"),
                        resp("Performance optimization", "Perf")),
                    List.of(
                        proj("Corporate Website", "🌐"),
                        proj("Admin Dashboard", "📊"),
                        proj("Landing Pages", "📄")),
                    List.of(
                        ach(15, "+", "Websites", "🌐"),
                        ach(5, "+", "Dashboards", "📊")),
                    3);

                saveWorkItem(type, "Software Developer Intern", "🌱", "Startup XYZ", "2022 - 2023",
                    "Ho Chi Minh City",
                    "Học hỏi và đóng góp vào các dự án thực tế, làm quen với quy trình phát triển phần mềm.",
                    List.of(
                        tech("Java", "J"), tech("Spring", "Sp"), tech("MySQL", "My"), tech("Git", "G")),
                    List.of(
                        resp("Học hỏi về SDLC và Agile", "Agile"),
                        resp("Assist trong phát triển tính năng", "Dev"),
                        resp("Viết unit tests", "Test"),
                        resp("Documentation", "Doc")),
                    List.of(proj("Task Management App", "✅")),
                    List.of(
                        ach(3, "+", "Months", "📅"),
                        ach(5, "+", "Features", "✨")),
                    4);

                log.info("Seeded Experience section data (type={})", type);
            } finally {
                AuditorContext.clear();
            }
        };
    }

    private void saveWorkItem(
        int type,
        String position,
        String positionIcon,
        String company,
        String period,
        String location,
        String description,
        List<ExperienceWorkItem.TechnologyJson> technologies,
        List<ExperienceWorkItem.ResponsibilityJson> responsibilities,
        List<ExperienceWorkItem.ProjectJson> projects,
        List<ExperienceWorkItem.AchievementJson> achievements,
        int sortOrder) {
        ExperienceWorkItem item = new ExperienceWorkItem();
        item.setSectionType(type);
        item.setPosition(position);
        item.setPositionIcon(positionIcon);
        item.setCompany(company);
        item.setPeriod(period);
        item.setLocation(location);
        item.setDescription(description);
        item.setTechnologies(technologies);
        item.setResponsibilities(responsibilities);
        item.setProjects(projects);
        item.setAchievements(achievements);
        item.setSortOrder(sortOrder);
        item.setIsActive(true);
        workItemRepository.save(item);
    }

    private static ExperienceWorkItem.TechnologyJson tech(String name, String icon) {
        ExperienceWorkItem.TechnologyJson json = new ExperienceWorkItem.TechnologyJson();
        json.setName(name);
        json.setIcon(icon);
        return json;
    }

    private static ExperienceWorkItem.ResponsibilityJson resp(String text, String icon) {
        ExperienceWorkItem.ResponsibilityJson json = new ExperienceWorkItem.ResponsibilityJson();
        json.setText(text);
        json.setIcon(icon);
        return json;
    }

    private static ExperienceWorkItem.ProjectJson proj(String name, String icon) {
        ExperienceWorkItem.ProjectJson json = new ExperienceWorkItem.ProjectJson();
        json.setName(name);
        json.setIcon(icon);
        return json;
    }

    private static ExperienceWorkItem.AchievementJson ach(int value, String suffix, String label, String icon) {
        ExperienceWorkItem.AchievementJson json = new ExperienceWorkItem.AchievementJson();
        json.setValue(value);
        json.setSuffix(suffix);
        json.setLabel(label);
        json.setIcon(icon);
        return json;
    }
}
