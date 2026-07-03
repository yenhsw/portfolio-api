package com.portfolio.module.contact.domain;

import com.portfolio.shared.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "contact_info_items")
@Getter
@Setter
@NoArgsConstructor
public class ContactInfoItem extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "label", nullable = false, length = 100)
    private String label;

    @Column(name = "value", nullable = false, length = 200)
    private String value;

    @Column(name = "link", length = 500)
    private String link;

    @Column(name = "icon_svg", nullable = false, columnDefinition = "TEXT")
    private String iconSvg;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
