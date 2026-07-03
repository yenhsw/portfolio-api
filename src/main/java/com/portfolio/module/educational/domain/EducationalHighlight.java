package com.portfolio.module.educational.domain;

import com.portfolio.shared.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "educational_highlights")
@Getter
@Setter
@NoArgsConstructor
public class EducationalHighlight extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "icon", nullable = false, length = 50)
    private String icon;

    @Column(name = "value_number", nullable = false)
    private Integer valueNumber;

    @Column(name = "value_suffix", length = 20)
    private String valueSuffix;

    @Column(name = "label", nullable = false, length = 150)
    private String label;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
