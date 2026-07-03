package com.portfolio.module.hero.domain;

import com.portfolio.shared.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "hero_buttons",
    uniqueConstraints = @UniqueConstraint(name = "uk_hero_buttons_type", columnNames = "section_type")
)
@Getter
@Setter
@NoArgsConstructor
public class HeroButtons extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "contact_label", nullable = false, length = 100)
    private String contactLabel;

    @Column(name = "contact_scroll_target", nullable = false, length = 100)
    private String contactScrollTarget;

    @Enumerated(EnumType.STRING)
    @Column(name = "contact_variant", nullable = false, length = 20)
    private HeroButtonVariant contactVariant;

    @Enumerated(EnumType.STRING)
    @Column(name = "contact_border_beam", nullable = false, length = 20)
    private HeroButtonBorderBeam contactBorderBeam;

    @Column(name = "contact_enabled", nullable = false)
    private Boolean contactEnabled = true;

    @Column(name = "cv_label", nullable = false, length = 100)
    private String cvLabel;

    @Column(name = "cv_url", nullable = false, length = 500)
    private String cvUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "cv_variant", nullable = false, length = 20)
    private HeroButtonVariant cvVariant;

    @Enumerated(EnumType.STRING)
    @Column(name = "cv_border_beam", nullable = false, length = 20)
    private HeroButtonBorderBeam cvBorderBeam;

    @Column(name = "cv_enabled", nullable = false)
    private Boolean cvEnabled = true;
}
