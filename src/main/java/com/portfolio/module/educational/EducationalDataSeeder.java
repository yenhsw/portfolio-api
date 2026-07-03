package com.portfolio.module.educational;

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
public class EducationalDataSeeder {

    private final EducationalSectionConfigRepository sectionRepository;
    private final EducationalHighlightRepository highlightRepository;
    private final EducationalTimelineRepository timelineRepository;
    private final EducationalCertificateRepository certificateRepository;
    private final EducationalFutureGoalRepository futureGoalRepository;

    @Bean
    @Order(30)
    CommandLineRunner seedEducationalData() {
        return args -> {
            if (sectionRepository.existsBySectionTypeAndDeletedFalse(EducationalConstants.SECTION_TYPE)) {
                log.info("Educational data already seeded");
                return;
            }

            try {
                AuditorContext.setAuditor("system");
                int type = EducationalConstants.SECTION_TYPE;

                EducationalSectionConfig section = new EducationalSectionConfig();
                section.setSectionType(type);
                section.setSectionTag("My Path");
                section.setTitleAccent("EDUCATIONAL");
                section.setTitleText("BACKGROUND");
                section.setSubtitle(
                    "Learning, Working and Growing - From education to professional achievements.");
                section.setCertificatesDividerText("Certifications & Achievements");
                section.setCertificatesSubTitle("Professional Certificates");
                section.setFutureGoalsDividerText("Future Goals");
                section.setFutureGoalsSubTitle("Future Goals");
                sectionRepository.save(section);

                saveHighlight(type, "🔗", 100, "+", "REST APIs Built", 1);
                saveHighlight(type, "📦", 10, "+", "Projects Completed", 2);
                saveHighlight(type, "📝", 500, "+", "Commits", 3);
                saveHighlight(type, "⏰", 3, "+", "Years Experience", 4);

                saveTimeline(type, "🎓", "Started Computer Science", "University Education", "2021",
                    "Began studying Information Technology at university. Learned programming fundamentals, data structures, and algorithms.",
                    List.of("C", "C++", "Java", "SQL"), 1);
                saveTimeline(type, "⚙️", "Backend Development", "Java & Spring Boot", "2022",
                    "Deep dived into backend development with Java and Spring Boot. Learned REST API design, database management, and microservices.",
                    List.of("Java", "Spring Boot", "PostgreSQL", "Hibernate"), 2);
                saveTimeline(type, "💼", "Software Developer Intern", "Professional Experience", "2023",
                    "Started internship at a tech company. Worked on real projects, learned Agile methodology, and improved coding skills.",
                    List.of("Java", "Spring", "MySQL", "Git"), 3);
                saveTimeline(type, "🚀", "Full Stack Development", "Frontend & Backend", "2024",
                    "Expanded skills to frontend development with Angular. Built complete full-stack applications from scratch.",
                    List.of("Angular", "TypeScript", "RxJS", "Spring Boot"), 4);
                saveTimeline(type, "💻", "Software Engineer", "DTMED Company", "2025",
                    "Joined DTMED as Software Engineer. Working on hospital information systems, building scalable solutions.",
                    List.of("Angular", "Spring Boot", "PostgreSQL", "Docker", "Redis"), 5);

                saveCertificate(type, "🏆", "Oracle Database", "Oracle Corporation", "2024", "Associate", 1);
                saveCertificate(type, "🐳", "Docker Fundamentals", "Docker Inc.", "2024", "Certified", 2);
                saveCertificate(type, "☁️", "AWS Cloud", "Amazon Web Services", "2025", "Practitioner", 3);
                saveCertificate(type, "☕", "Java Programming", "Oracle", "2023", "OCP", 4);
                saveCertificate(type, "🅰️", "Angular Development", "Google", "2024", "Expert", 5);
                saveCertificate(type, "📜", "TOEFL Certificate", "ETS", "2023", "Score 750", 6);

                saveFutureGoal(type, "☁️", "Cloud Architecture", "AWS, Azure, GCP expertise", 1);
                saveFutureGoal(type, "☸️", "Kubernetes", "Container orchestration mastery", 2);
                saveFutureGoal(type, "🤖", "AI/ML Integration", "Machine learning applications", 3);
                saveFutureGoal(type, "🏗️", "System Design", "Scalable system architecture", 4);
                saveFutureGoal(type, "👑", "Tech Leadership", "Team lead and mentoring", 5);

                log.info("Seeded Educational section data (type={})", type);
            } finally {
                AuditorContext.clear();
            }
        };
    }

    private void saveHighlight(int type, String icon, int valueNumber, String valueSuffix,
                               String label, int sortOrder) {
        EducationalHighlight highlight = new EducationalHighlight();
        highlight.setSectionType(type);
        highlight.setIcon(icon);
        highlight.setValueNumber(valueNumber);
        highlight.setValueSuffix(valueSuffix);
        highlight.setLabel(label);
        highlight.setSortOrder(sortOrder);
        highlight.setIsActive(true);
        highlightRepository.save(highlight);
    }

    private void saveTimeline(int type, String icon, String institutionName, String courseName,
                              String year, String description, List<String> technologies, int sortOrder) {
        EducationalTimelineItem item = new EducationalTimelineItem();
        item.setSectionType(type);
        item.setIcon(icon);
        item.setInstitutionName(institutionName);
        item.setCourseName(courseName);
        item.setYear(year);
        item.setDescription(description);
        item.setTechnologies(technologies);
        item.setSortOrder(sortOrder);
        item.setIsActive(true);
        timelineRepository.save(item);
    }

    private void saveCertificate(int type, String icon, String name, String provider,
                                 String year, String badge, int sortOrder) {
        EducationalCertificate certificate = new EducationalCertificate();
        certificate.setSectionType(type);
        certificate.setIcon(icon);
        certificate.setName(name);
        certificate.setProvider(provider);
        certificate.setYear(year);
        certificate.setBadge(badge);
        certificate.setSortOrder(sortOrder);
        certificate.setIsActive(true);
        certificateRepository.save(certificate);
    }

    private void saveFutureGoal(int type, String icon, String title, String description, int sortOrder) {
        EducationalFutureGoal goal = new EducationalFutureGoal();
        goal.setSectionType(type);
        goal.setIcon(icon);
        goal.setTitle(title);
        goal.setDescription(description);
        goal.setSortOrder(sortOrder);
        goal.setIsActive(true);
        futureGoalRepository.save(goal);
    }
}
