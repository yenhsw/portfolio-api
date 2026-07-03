package com.portfolio.infrastructure.mail;

import com.portfolio.config.MailProperties;
import com.portfolio.module.contact.domain.ContactMailReceiveConfigRepository;
import com.portfolio.module.contact.domain.ContactMailSendConfig;
import com.portfolio.module.contact.domain.ContactMailSendConfigRepository;
import com.portfolio.module.message.domain.ContactMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContactMailService {

    private final JavaMailSender defaultMailSender;
    private final DynamicMailSenderFactory mailSenderFactory;
    private final ContactMailSendConfigRepository sendConfigRepository;
    private final ContactMailReceiveConfigRepository receiveConfigRepository;
    private final MailProperties mailProperties;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public void sendContactNotification(ContactMessage message, int sectionType) {
        String to = resolveNotificationEmail(sectionType);
        if (!StringUtils.hasText(to)) {
            log.warn("Notification email not configured for type={} — skipped contact notification", sectionType);
            return;
        }

        sendConfigRepository.findFirstByDeletedFalse()
            .ifPresentOrElse(
                send -> sendWithDbConfig(message, send, to),
                () -> sendWithYamlFallback(message, to)
            );
    }

    private String resolveNotificationEmail(int sectionType) {
        return receiveConfigRepository.findBySectionTypeAndDeletedFalse(sectionType)
            .map(config -> config.getNotificationEmail())
            .filter(StringUtils::hasText)
            .orElseGet(() -> StringUtils.hasText(mailProperties.getTo()) ? mailProperties.getTo() : null);
    }

    private void sendWithDbConfig(ContactMessage message, ContactMailSendConfig send, String to) {
        if (!Boolean.TRUE.equals(send.getEnabled())) {
            log.info("Mail send disabled in DB — skipped notification for message {}", message.getId());
            return;
        }
        if (!StringUtils.hasText(send.getFromEmail())) {
            log.warn("fromEmail not configured — skipped contact notification");
            return;
        }

        SimpleMailMessage mail = buildMailMessage(message, send.getFromEmail(), to, send.getSubjectPrefix());
        mailSenderFactory.create(send).send(mail);
        log.info("Contact notification sent to {}", to);
    }

    private void sendWithYamlFallback(ContactMessage message, String to) {
        if (!mailProperties.isEnabled()) {
            log.info("Mail disabled — skipped notification for contact message {}", message.getId());
            return;
        }

        String from = StringUtils.hasText(mailProperties.getFrom()) ? mailProperties.getFrom() : mailUsername;
        if (!StringUtils.hasText(from)) {
            log.warn("Mail from address not configured — skipped contact notification");
            return;
        }

        SimpleMailMessage mail = buildMailMessage(message, from, to, mailProperties.getSubjectPrefix());
        defaultMailSender.send(mail);
        log.info("Contact notification sent to {} (yaml fallback)", to);
    }

    private SimpleMailMessage buildMailMessage(
            ContactMessage message, String from, String to, String subjectPrefix) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(to);
        mail.setReplyTo(message.getEmail());
        String prefix = StringUtils.hasText(subjectPrefix) ? subjectPrefix : "[Portfolio Contact]";
        mail.setSubject(prefix + " " + message.getSubject());
        mail.setText(buildBody(message));
        return mail;
    }

    private String buildBody(ContactMessage message) {
        StringBuilder body = new StringBuilder();
        body.append("Bạn có tin nhắn mới từ portfolio contact form:\n\n");
        body.append("Họ tên: ").append(message.getFullName()).append('\n');
        body.append("Email: ").append(message.getEmail()).append('\n');
        if (StringUtils.hasText(message.getPhone())) {
            body.append("Phone: ").append(message.getPhone()).append('\n');
        }
        body.append("Subject: ").append(message.getSubject()).append("\n\n");
        body.append("Message:\n").append(message.getMessage()).append("\n\n");
        body.append("---\n");
        body.append("Message ID: ").append(message.getId()).append('\n');
        body.append("Received at: ").append(message.getCreatedAt());
        return body.toString();
    }
}
