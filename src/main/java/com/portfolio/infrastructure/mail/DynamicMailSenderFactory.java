package com.portfolio.infrastructure.mail;

import com.portfolio.module.contact.domain.ContactMailSendConfig;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Component
public class DynamicMailSenderFactory {

    public JavaMailSender create(ContactMailSendConfig config) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(config.getSmtpHost());
        sender.setPort(config.getSmtpPort());
        sender.setUsername(config.getSmtpUsername());
        sender.setPassword(config.getSmtpPassword());
        sender.setDefaultEncoding(
            config.getDefaultEncoding() != null ? config.getDefaultEncoding() : StandardCharsets.UTF_8.name());
        sender.setProtocol("smtp");

        Properties props = sender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", String.valueOf(Boolean.TRUE.equals(config.getSmtpAuth())));
        props.put("mail.smtp.starttls.enable", String.valueOf(Boolean.TRUE.equals(config.getStartTlsEnable())));
        props.put("mail.smtp.starttls.required", String.valueOf(Boolean.TRUE.equals(config.getStartTlsEnable())));
        sender.setJavaMailProperties(props);
        return sender;
    }
}
