package com.portfolio.module.contact.domain;

import com.portfolio.shared.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "contact_mail_send_configs")
@Getter
@Setter
@NoArgsConstructor
public class ContactMailSendConfig extends BaseEntity {

    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    @Column(name = "smtp_host", nullable = false, length = 255)
    private String smtpHost;

    @Column(name = "smtp_port", nullable = false)
    private Integer smtpPort = 587;

    @Column(name = "smtp_username", nullable = false, length = 255)
    private String smtpUsername;

    @Column(name = "smtp_password", nullable = false, length = 255)
    private String smtpPassword;

    @Column(name = "from_email", nullable = false, length = 255)
    private String fromEmail;

    @Column(name = "subject_prefix", nullable = false, length = 100)
    private String subjectPrefix = "[Portfolio Contact]";

    @Column(name = "default_encoding", nullable = false, length = 20)
    private String defaultEncoding = "UTF-8";

    @Column(name = "smtp_auth", nullable = false)
    private Boolean smtpAuth = true;

    @Column(name = "start_tls_enable", nullable = false)
    private Boolean startTlsEnable = true;
}
