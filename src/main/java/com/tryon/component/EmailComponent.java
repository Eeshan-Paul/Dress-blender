package com.tryon.component;

import com.tryon.component.model.UserModel;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.UnsupportedEncodingException;

/**
 * Component — EmailComponent
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailComponent {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async
    public void sendVerificationEmail(UserModel user, String verificationUrl) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            Context context = new Context();
            context.setVariable("fullName", user.getName());
            context.setVariable("verificationUrl", verificationUrl);

            String htmlBody = templateEngine.process("email/verification", context);

            helper.setFrom(fromEmail, "DressBlender App");
            helper.setTo(user.getEmail());
            helper.setSubject("Verify your email — DressBlender");
            helper.setText(htmlBody, true);

            mailSender.send(message);
            log.info("Verification email sent to {}", user.getEmail());
        } catch (MessagingException | UnsupportedEncodingException e) {
            log.error("Failed to send verification email to {}", user.getEmail(), e);
            throw new RuntimeException("Failed to send verification email", e);
        }
    }
}
