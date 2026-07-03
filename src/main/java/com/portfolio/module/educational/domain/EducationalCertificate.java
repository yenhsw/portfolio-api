package com.portfolio.module.educational.domain;

import com.portfolio.shared.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "educational_certificates")
@Getter
@Setter
@NoArgsConstructor
public class EducationalCertificate extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "icon", nullable = false, length = 50)
    private String icon;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "provider", nullable = false, length = 200)
    private String provider;

    @Column(name = "year", nullable = false, length = 20)
    private String year;

    @Column(name = "badge", nullable = false, length = 100)
    private String badge;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
