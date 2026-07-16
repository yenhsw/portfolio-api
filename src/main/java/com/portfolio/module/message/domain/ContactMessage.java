package com.portfolio.module.message.domain;

import com.portfolio.shared.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "contact_messages")
@Getter
@Setter
@NoArgsConstructor
public class ContactMessage extends BaseEntity {

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "subject", nullable = false, length = 150)
    private String subject;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "priority", nullable = false, length = 20)
    private String priority = "medium";

    @Column(name = "status", nullable = false, length = 20)
    private String status = "new";

    @Column(name = "folder", nullable = false, length = 20)
    private String folder = "inbox";

    @Column(name = "is_starred", nullable = false)
    private Boolean isStarred = false;

    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;

    @Column(name = "section_type")
    private Integer sectionType = 1;
}
