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
    name = "contact_form_settings",
    uniqueConstraints = @UniqueConstraint(name = "uk_contact_form_settings_type", columnNames = "section_type")
)
@Getter
@Setter
@NoArgsConstructor
public class ContactFormSettings extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    @Column(name = "message_max_length", nullable = false)
    private Integer messageMaxLength = 500;

    @Column(name = "success_message", nullable = false, length = 300)
    private String successMessage;
}
