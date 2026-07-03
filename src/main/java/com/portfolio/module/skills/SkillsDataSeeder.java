package com.portfolio.module.skills;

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

import java.util.UUID;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class SkillsDataSeeder {

    private final SkillsSectionConfigRepository sectionRepository;
    private final SkillsStatisticRepository statisticRepository;
    private final SkillsCategoryRepository categoryRepository;
    private final SkillsItemRepository skillRepository;

    @Bean
    @Order(50)
    CommandLineRunner seedSkillsData() {
        return args -> {
            if (sectionRepository.existsBySectionTypeAndDeletedFalse(SkillsConstants.SECTION_TYPE)) {
                log.info("Skills data already seeded");
                return;
            }

            try {
                AuditorContext.setAuditor("system");
                int type = SkillsConstants.SECTION_TYPE;

                SkillsSectionConfig section = new SkillsSectionConfig();
                section.setSectionType(type);
                section.setSectionTag("What I Know");
                section.setTitleAccent("TECH");
                section.setTitleText("STACK");
                section.setSubtitle(
                    "Technologies I Work With - Building modern, scalable applications with cutting-edge tools.");
                sectionRepository.save(section);

                saveStatistic(type, 15, "+", "Technologies", 1);
                saveStatistic(type, 100, "+", "REST APIs", 2);
                saveStatistic(type, 10, "+", "Projects", 3);
                saveStatistic(type, 3, "+", "Years Experience", 4);

                UUID frontend = saveCategory(type, "Frontend", "🎨", "#00f5ff", 1);
                UUID backend = saveCategory(type, "Backend", "⚙️", "#8b5cf6", 2);
                UUID database = saveCategory(type, "Database", "🗄️", "#f59e0b", 3);
                UUID tools = saveCategory(type, "Tools", "🔧", "#10b981", 4);

                saveSkill(type, frontend, "Angular",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/angular/angular-original.svg", 90, 1);
                saveSkill(type, frontend, "TypeScript",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/typescript/typescript-original.svg", 88, 2);
                saveSkill(type, frontend, "HTML/CSS",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/html5/html5-original.svg", 92, 3);
                saveSkill(type, frontend, "SCSS",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/sass/sass-original.svg", 85, 4);
                saveSkill(type, frontend, "RxJS",
                    "https://rxjs.tech/assets/images/logos/RxJS_Logo_Colored.svg", 80, 5);
                saveSkill(type, frontend, "Angular Signals",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/angular/angular-original.svg", 75, 6);

                saveSkill(type, backend, "Java",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/java/java-original.svg", 88, 1);
                saveSkill(type, backend, "Spring Boot",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/spring/spring-original.svg", 85, 2);
                saveSkill(type, backend, "REST API",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/swagger/swagger-original.svg", 92, 3);
                saveSkill(type, backend, "JWT",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/json/json-original.svg", 82, 4);
                saveSkill(type, backend, "Hibernate",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/java/java-original.svg", 78, 5);
                saveSkill(type, backend, "Microservices",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/docker/docker-original.svg", 75, 6);

                saveSkill(type, database, "PostgreSQL",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/postgresql/postgresql-original.svg", 85, 1);
                saveSkill(type, database, "Oracle",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/oracle/oracle-original.svg", 72, 2);
                saveSkill(type, database, "MySQL",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/mysql/mysql-original.svg", 80, 3);
                saveSkill(type, database, "MongoDB",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/mongodb/mongodb-original.svg", 70, 4);
                saveSkill(type, database, "Redis",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/redis/redis-original.svg", 68, 5);
                saveSkill(type, database, "SQL",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/mysql/mysql-original.svg", 88, 6);

                saveSkill(type, tools, "Git",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/git/git-original.svg", 90, 1);
                saveSkill(type, tools, "Docker",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/docker/docker-original.svg", 82, 2);
                saveSkill(type, tools, "Linux",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/linux/linux-original.svg", 78, 3);
                saveSkill(type, tools, "VS Code",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/vscode/vscode-original.svg", 92, 4);
                saveSkill(type, tools, "Postman",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/postman/postman-original.svg", 88, 5);
                saveSkill(type, tools, "Nginx",
                    "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/nginx/nginx-original.svg", 70, 6);

                log.info("Seeded Skills section data (type={})", type);
            } finally {
                AuditorContext.clear();
            }
        };
    }

    private void saveStatistic(int type, int valueNumber, String valueSuffix, String label, int sortOrder) {
        SkillsStatistic statistic = new SkillsStatistic();
        statistic.setSectionType(type);
        statistic.setValueNumber(valueNumber);
        statistic.setValueSuffix(valueSuffix);
        statistic.setLabel(label);
        statistic.setSortOrder(sortOrder);
        statistic.setIsActive(true);
        statisticRepository.save(statistic);
    }

    private UUID saveCategory(int type, String name, String icon, String color, int sortOrder) {
        SkillsCategory category = new SkillsCategory();
        category.setSectionType(type);
        category.setName(name);
        category.setIcon(icon);
        category.setColor(color);
        category.setSortOrder(sortOrder);
        category.setIsActive(true);
        return categoryRepository.save(category).getId();
    }

    private void saveSkill(int type, UUID categoryId, String name, String logo, int level, int sortOrder) {
        SkillsItem skill = new SkillsItem();
        skill.setSectionType(type);
        skill.setCategoryId(categoryId);
        skill.setName(name);
        skill.setLogo(logo);
        skill.setLevel(level);
        skill.setSortOrder(sortOrder);
        skill.setIsActive(true);
        skillRepository.save(skill);
    }
}
