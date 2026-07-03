package com.portfolio.module.educational.domain;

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
    name = "educational_section_configs",
    uniqueConstraints = @UniqueConstraint(name = "uk_educational_section_configs_type", columnNames = "section_type")
)
@Getter
@Setter
@NoArgsConstructor
public class EducationalSectionConfig extends BaseEntity {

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

    @Column(name = "certificates_divider_text", nullable = false, length = 200)
    private String certificatesDividerText;

    @Column(name = "certificates_sub_title", nullable = false, length = 200)
    private String certificatesSubTitle;

    @Column(name = "future_goals_divider_text", nullable = false, length = 200)
    private String futureGoalsDividerText;

    @Column(name = "future_goals_sub_title", nullable = false, length = 200)
    private String futureGoalsSubTitle;
}
