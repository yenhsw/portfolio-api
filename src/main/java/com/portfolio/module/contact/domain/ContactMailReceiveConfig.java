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
    name = "contact_mail_receive_configs",
    uniqueConstraints = @UniqueConstraint(name = "uk_contact_mail_receive_type", columnNames = "section_type")
)
@Getter
@Setter
@NoArgsConstructor
public class ContactMailReceiveConfig extends BaseEntity {

    @Column(name = "section_type", nullable = false)
    private Integer sectionType;

    @Column(name = "notification_email", nullable = false, length = 255)
    private String notificationEmail;
}
