package com.portfolio.module.experience.domain;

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
@Table(name = "experience_work_items")
@Getter
@Setter
@NoArgsConstructor
public class ExperienceWorkItem extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "position", nullable = false, length = 100)
    private String position;

    @Column(name = "position_icon", nullable = false, length = 20)
    private String positionIcon;

    @Column(name = "company", nullable = false, length = 100)
    private String company;

    @Column(name = "period", nullable = false, length = 50)
    private String period;

    @Column(name = "location", nullable = false, length = 100)
    private String location;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "technologies", nullable = false, columnDefinition = "jsonb")
    private List<TechnologyJson> technologies = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "responsibilities", nullable = false, columnDefinition = "jsonb")
    private List<ResponsibilityJson> responsibilities = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "projects", nullable = false, columnDefinition = "jsonb")
    private List<ProjectJson> projects = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "achievements", nullable = false, columnDefinition = "jsonb")
    private List<AchievementJson> achievements = new ArrayList<>();

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class TechnologyJson {
        private String name;
        private String icon;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class ResponsibilityJson {
        private String text;
        private String icon;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class ProjectJson {
        private String name;
        private String icon;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class AchievementJson {
        private Integer value;
        private String suffix;
        private String label;
        private String icon;
    }
}
