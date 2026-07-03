package com.portfolio.module.contact.domain;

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
    name = "contact_cta_configs",
    uniqueConstraints = @UniqueConstraint(name = "uk_contact_cta_configs_type", columnNames = "section_type")
)
@Getter
@Setter
@NoArgsConstructor
public class ContactCtaConfig extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "primary_label", nullable = false, length = 100)
    private String primaryLabel;

    @Column(name = "primary_link", nullable = false, length = 500)
    private String primaryLink;

    @Column(name = "secondary_label", nullable = false, length = 100)
    private String secondaryLabel;

    @Column(name = "secondary_link", nullable = false, length = 500)
    private String secondaryLink;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
