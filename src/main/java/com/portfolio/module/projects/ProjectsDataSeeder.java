package com.portfolio.module.projects;

import com.portfolio.module.projects.domain.ProjectsFilter;
import com.portfolio.module.projects.domain.ProjectsFilterRepository;
import com.portfolio.module.projects.domain.ProjectsItem;
import com.portfolio.module.projects.domain.ProjectsItemRepository;
import com.portfolio.module.projects.domain.ProjectsSectionConfig;
import com.portfolio.module.projects.domain.ProjectsSectionConfigRepository;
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
public class ProjectsDataSeeder {

    private final ProjectsSectionConfigRepository sectionRepository;
    private final ProjectsFilterRepository filterRepository;
    private final ProjectsItemRepository projectRepository;

    @Bean
    @Order(60)
    CommandLineRunner seedProjectsData() {
        return args -> {
            if (sectionRepository.existsBySectionTypeAndDeletedFalse(ProjectsConstants.SECTION_TYPE)) {
                log.info("Projects data already seeded");
                return;
            }

            try {
                AuditorContext.setAuditor("system");
                int type = ProjectsConstants.SECTION_TYPE;

                ProjectsSectionConfig section = new ProjectsSectionConfig();
                section.setSectionType(type);
                section.setSectionTag("My Work");
                section.setTitleAccent("FEATURED");
                section.setTitleText("PROJECTS");
                section.setSubtitle(
                    "Some projects I have worked on - Showcasing my skills and experience in building scalable applications.");
                sectionRepository.save(section);

                saveFilter(type, "all", "All", 1);
                saveFilter(type, "angular", "Angular", 2);
                saveFilter(type, "spring", "Spring Boot", 3);
                saveFilter(type, "java", "Java", 4);
                saveFilter(type, "postgresql", "PostgreSQL", 5);
                saveFilter(type, "dotnet", ".NET", 6);

                seedHospitalProject(type);
                seedEcommerceProject(type);
                seedDashboardProject(type);
                seedCustomerCareProject(type);
                seedInventoryProject(type);
                seedFinanceProject(type);

                log.info("Seeded Projects section data (type={})", type);
            } finally {
                AuditorContext.clear();
            }
        };
    }

    private void seedHospitalProject(int type) {
        saveProject(type, "Hospital Information System", "Software Engineer",
            "Comprehensive hospital management platform with patient records, appointment scheduling, and medical inventory.",
            "A full-stack hospital management system designed to streamline healthcare operations.",
            List.of(tech("Angular", "frontend"), tech("Spring Boot", "backend"), tech("PostgreSQL", "database"),
                tech("Docker", "devops"), tech("Redis", "backend"), tech("RabbitMQ", "backend")),
            "completed", true, "/assets/projects/hospital.jpg",
            "https://hospital-demo.com", "https://github.com/yenhs/hospital-system",
            List.of(stat("Modules", "15+", "📦"), stat("REST APIs", "50+", "🔗"),
                stat("Tables", "30+", "🗄️"), stat("Team", "5", "👥")),
            "Jan 2025", "Present",
            List.of("Design and implement RESTful APIs", "Build responsive Angular components",
                "Optimize database queries and performance", "Implement real-time notifications", "Code review and mentoring"),
            List.of("Patient management with history tracking", "Appointment scheduling with conflict detection",
                "Medical inventory with low-stock alerts", "Revenue and financial reports", "Role-based access control"),
            List.of("Reduced processing time by 40%", "99.9% uptime"),
            5, "6+ months", 1);
    }

    private void seedEcommerceProject(int type) {
        saveProject(type, "E-Commerce Platform", "Backend Developer",
            "Scalable microservices-based e-commerce platform with order management and payment integration.",
            "Enterprise-grade e-commerce solution with microservices architecture.",
            List.of(tech("Java", "backend"), tech("Spring Boot", "backend"), tech("PostgreSQL", "database"),
                tech("Docker", "devops"), tech("MongoDB", "database"), tech("Kubernetes", "devops")),
            "completed", true, "/assets/projects/ecommerce.jpg",
            null, "https://github.com/yenhs/ecommerce",
            List.of(stat("Services", "8", "⚙️"), stat("REST APIs", "100+", "🔗"),
                stat("DBs", "3", "🗄️"), stat("Team", "8", "👥")),
            "Mar 2024", "Dec 2024",
            List.of("Design microservices architecture", "Implement API Gateway", "Build event-driven messaging system",
                "Optimize database performance", "CI/CD pipeline setup"),
            List.of("Product catalog with search", "Shopping cart and wishlist", "Order processing workflow",
                "Payment gateway integration", "Inventory management"),
            List.of("Handles 1000+ concurrent users", "99.95% uptime"),
            8, "10 months", 2);
    }

    private void seedDashboardProject(int type) {
        saveProject(type, "Admin Dashboard", "Frontend Developer",
            "Modern admin dashboard with real-time analytics, reporting, and user management.",
            "Feature-rich admin dashboard for business intelligence.",
            List.of(tech("Angular", "frontend"), tech("TypeScript", "frontend"), tech("SCSS", "frontend"),
                tech("RxJS", "frontend"), tech("Chart.js", "frontend")),
            "completed", false, "/assets/projects/dashboard.jpg",
            "https://dashboard-demo.com", null,
            List.of(stat("Pages", "20+", "📄"), stat("Charts", "15+", "📊"),
                stat("Reports", "10+", "📈"), stat("Team", "3", "👥")),
            "Jun 2023", "Feb 2024",
            List.of("Build reusable component library", "Implement reactive data streams",
                "Create interactive charts and visualizations", "Responsive design implementation", "Performance optimization"),
            List.of("Real-time data visualization", "User management module", "Sales analytics dashboard",
                "Custom report builder", "Notification system"),
            List.of("Reduced load time by 50%", "Mobile-first approach"),
            3, "8 months", 3);
    }

    private void seedCustomerCareProject(int type) {
        saveProject(type, "Customer Care Portal", "Full Stack Developer",
            "Customer service portal with ticket management, live chat, and knowledge base.",
            "Comprehensive customer support solution.",
            List.of(tech("Angular", "frontend"), tech(".NET Core", "backend"), tech("SQL Server", "database"),
                tech("Azure", "devops"), tech("SignalR", "backend")),
            "in-progress", false, "/assets/projects/care.jpg",
            null, null,
            List.of(stat("Tickets", "Daily", "🎫"), stat("Users", "1000+", "👤"),
                stat("Team", "4", "👥"), stat("Duration", "4mo", "⏱️")),
            "Oct 2025", "Present",
            List.of("Full stack development", "Real-time chat implementation", "Ticket workflow design",
                "Knowledge base system", "Integration with CRM"),
            List.of("Multi-channel ticket management", "Live chat with typing indicators", "AI-powered chatbot",
                "Knowledge base with search", "Customer satisfaction surveys"),
            List.of("60% faster response time"),
            4, "4 months", 4);
    }

    private void seedInventoryProject(int type) {
        saveProject(type, "Inventory Management", "Backend Developer",
            "Warehouse inventory system with barcode scanning and stock tracking.",
            "Enterprise inventory management solution.",
            List.of(tech("Java", "backend"), tech("Spring Boot", "backend"), tech("PostgreSQL", "database"),
                tech("Redis", "backend"), tech("Docker", "devops")),
            "completed", false, "/assets/projects/inventory.jpg",
            null, null,
            List.of(stat("Items", "100K+", "📦"), stat("APIs", "30+", "🔗"),
                stat("Locations", "5", "📍"), stat("Team", "3", "👥")),
            "Jan 2024", "May 2024",
            List.of("API development", "Barcode integration", "Stock level automation", "Report generation", "System optimization"),
            List.of("Barcode/QR code scanning", "Real-time stock updates", "Low stock alerts",
                "Multi-warehouse support", "Purchase order management"),
            List.of("Reduced stock discrepancies by 95%"),
            3, "5 months", 5);
    }

    private void seedFinanceProject(int type) {
        saveProject(type, "Personal Finance App", "Software Engineer",
            "Mobile-first personal finance tracking application with budgeting and investment tracking.",
            "Personal finance management solution.",
            List.of(tech("Angular", "frontend"), tech("Spring Boot", "backend"), tech("PostgreSQL", "database"),
                tech("Docker", "devops")),
            "open-source", false, "/assets/projects/finance.jpg",
            "https://finance-demo.com", "https://github.com/yenhs/finance-app",
            List.of(stat("Downloads", "500+", "📥"), stat("Stars", "50+", "⭐"),
                stat("Features", "20+", "✨"), stat("Team", "1", "👤")),
            "Aug 2024", "Present",
            List.of("Solo development", "Feature planning", "User feedback implementation", "Documentation", "Community support"),
            List.of("Expense tracking with categories", "Budget planning and alerts", "Investment portfolio view",
                "Bill reminders", "Financial reports"),
            List.of("500+ active users", "Open source contribution"),
            1, "Ongoing", 6);
    }

    private void saveFilter(int type, String key, String label, int sortOrder) {
        ProjectsFilter filter = new ProjectsFilter();
        filter.setSectionType(type);
        filter.setFilterKey(key);
        filter.setLabel(label);
        filter.setSortOrder(sortOrder);
        filter.setIsActive(true);
        filterRepository.save(filter);
    }

    private void saveProject(
        int type,
        String name,
        String role,
        String description,
        String longDescription,
        List<ProjectsItem.TechnologyJson> technologies,
        String status,
        boolean isFeatured,
        String image,
        String demoUrl,
        String githubUrl,
        List<ProjectsItem.StatisticJson> statistics,
        String startDate,
        String endDate,
        List<String> responsibilities,
        List<String> features,
        List<String> achievements,
        int teamSize,
        String duration,
        int sortOrder) {
        ProjectsItem project = new ProjectsItem();
        project.setSectionType(type);
        project.setName(name);
        project.setRole(role);
        project.setDescription(description);
        project.setLongDescription(longDescription);
        project.setTechnologies(technologies);
        project.setStatus(status);
        project.setIsFeatured(isFeatured);
        project.setImage(image);
        project.setDemoUrl(demoUrl);
        project.setGithubUrl(githubUrl);
        project.setStatistics(statistics);
        project.setStartDate(startDate);
        project.setEndDate(endDate);
        project.setResponsibilities(responsibilities);
        project.setFeatures(features);
        project.setAchievements(achievements);
        project.setTeamSize(teamSize);
        project.setDuration(duration);
        project.setSortOrder(sortOrder);
        project.setIsActive(true);
        projectRepository.save(project);
    }

    private static ProjectsItem.TechnologyJson tech(String name, String category) {
        ProjectsItem.TechnologyJson json = new ProjectsItem.TechnologyJson();
        json.setName(name);
        json.setCategory(category);
        return json;
    }

    private static ProjectsItem.StatisticJson stat(String label, String value, String icon) {
        ProjectsItem.StatisticJson json = new ProjectsItem.StatisticJson();
        json.setLabel(label);
        json.setValue(value);
        json.setIcon(icon);
        return json;
    }
}
