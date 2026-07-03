package com.portfolio.module.educational.domain;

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
@Table(name = "educational_timeline")
@Getter
@Setter
@NoArgsConstructor
public class EducationalTimelineItem extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "icon", nullable = false, length = 50)
    private String icon;

    @Column(name = "institution_name", nullable = false, length = 200)
    private String institutionName;

    @Column(name = "course_name", nullable = false, length = 200)
    private String courseName;

    @Column(name = "year", nullable = false, length = 20)
    private String year;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "technologies", nullable = false, columnDefinition = "jsonb")
    private List<String> technologies = new ArrayList<>();

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
