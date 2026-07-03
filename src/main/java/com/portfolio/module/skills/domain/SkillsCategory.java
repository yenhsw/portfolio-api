package com.portfolio.module.skills.domain;

import com.portfolio.shared.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "skills_categories")
@Getter
@Setter
@NoArgsConstructor
public class SkillsCategory extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "icon", length = 50)
    private String icon;

    @Column(name = "color", nullable = false, length = 7)
    private String color;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
