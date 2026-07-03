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
    name = "contact_map_configs",
    uniqueConstraints = @UniqueConstraint(name = "uk_contact_map_configs_type", columnNames = "section_type")
)
@Getter
@Setter
@NoArgsConstructor
public class ContactMapConfig extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "icon", length = 20)
    private String icon;

    @Column(name = "text", nullable = false, length = 200)
    private String text;

    @Column(name = "google_map_url", length = 500)
    private String googleMapUrl;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
