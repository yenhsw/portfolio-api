package com.portfolio.module.experience.domain;

import com.portfolio.shared.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "experience_section_configs",
    uniqueConstraints = @UniqueConstraint(name = "uk_experience_section_configs_type", columnNames = "section_type")
)
@Getter
@Setter
@NoArgsConstructor
public class ExperienceSectionConfig extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "section_tag", nullable = false, length = 100)
    private String sectionTag;

    @Column(name = "title_accent", nullable = false, length = 100)
    private String titleAccent;

    @Column(name = "title_text", nullable = false, length = 100)
    private String titleText;

    @Column(name = "subtitle", nullable = false, columnDefinition = "TEXT")
    private String subtitle;
}
