package com.portfolio.module.projects.domain;

import com.portfolio.shared.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects_items")
@Getter
@Setter
@NoArgsConstructor
public class ProjectsItem extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "role", nullable = false, length = 100)
    private String role;

    @Column(name = "description", nullable = false, length = 500)
    private String description;

    @Column(name = "long_description", columnDefinition = "TEXT")
    private String longDescription;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "technologies", nullable = false, columnDefinition = "jsonb")
    private List<TechnologyJson> technologies = new ArrayList<>();

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured = false;

    @Column(name = "image", length = 500)
    private String image;

    @Column(name = "demo_url", length = 500)
    private String demoUrl;

    @Column(name = "github_url", length = 500)
    private String githubUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "statistics", nullable = false, columnDefinition = "jsonb")
    private List<StatisticJson> statistics = new ArrayList<>();

    @Column(name = "start_date", nullable = false, length = 50)
    private String startDate;

    @Column(name = "end_date", nullable = false, length = 50)
    private String endDate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "responsibilities", nullable = false, columnDefinition = "jsonb")
    private List<String> responsibilities = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "features", nullable = false, columnDefinition = "jsonb")
    private List<String> features = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "achievements", nullable = false, columnDefinition = "jsonb")
    private List<String> achievements = new ArrayList<>();

    @Column(name = "team_size", nullable = false)
    private Integer teamSize;

    @Column(name = "duration", nullable = false, length = 50)
    private String duration;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class TechnologyJson {
        private String name;
        private String category;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class StatisticJson {
        private String label;
        private String value;
        private String icon;
    }
}
