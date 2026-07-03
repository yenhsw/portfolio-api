package com.portfolio.module.hero.domain;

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
    name = "hero_section_configs",
    uniqueConstraints = @UniqueConstraint(name = "uk_hero_section_configs_type", columnNames = "section_type")
)
@Getter
@Setter
@NoArgsConstructor
public class HeroSectionConfig extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "greeting", nullable = false, length = 255)
    private String greeting;

    @Column(name = "name_text", nullable = false, length = 150)
    private String nameText;

    @Column(name = "name_accent", nullable = false, length = 150)
    private String nameAccent;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "typing_prefix", length = 20)
    private String typingPrefix;
}
