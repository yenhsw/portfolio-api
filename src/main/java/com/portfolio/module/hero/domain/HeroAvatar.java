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
    name = "hero_avatars",
    uniqueConstraints = @UniqueConstraint(name = "uk_hero_avatars_type", columnNames = "section_type")
)
@Getter
@Setter
@NoArgsConstructor
public class HeroAvatar extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(name = "alt", nullable = false, length = 150)
    private String alt;

    @Column(name = "fallback_initials", nullable = false, length = 4)
    private String fallbackInitials;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
