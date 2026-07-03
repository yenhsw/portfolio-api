package com.portfolio.module.hero.domain;

import com.portfolio.shared.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "hero_social_links")
@Getter
@Setter
@NoArgsConstructor
public class HeroSocialLink extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "icon", nullable = false, length = 500)
    private String icon;

    @Column(name = "url", nullable = false, length = 500)
    private String url;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
