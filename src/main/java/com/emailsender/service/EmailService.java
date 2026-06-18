package com.emailsender.service;

import com.emailsender.model.EmailRequest;
import com.emailsender.model.EmailStatus;
import com.emailsender.model.EmailSummary;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    /**
     * Sends emails sequentially to all parsed recipients from the EmailRequest.
     * Continues sending even if individual emails fail.
     *
     * @param request the email sending request containing recipients, subject, body, and optional attachment.
     * @return an EmailSummary containing metrics and details of each email status.
     */
    public EmailSummary sendEmails(EmailRequest request) {
        EmailSummary summary = new EmailSummary();
        List<String> recipients = parseRecipients(request.getRecipients());

        if (recipients.isEmpty()) {
            logger.warn("No valid email addresses provided in the request.");
            return summary;
        }

        if (mailSender == null) {
            logger.error("JavaMailSender bean is not configured or available.");
            for (String email : recipients) {
                EmailStatus status = new EmailStatus(email, "FAILED", "SMTP Mail Sender is not configured. Please check application.properties credentials.");
                summary.addStatus(status);
                logger.error("Failed to send email to {}: Mail sender is not configured", email);
            }
            return summary;
        }

        // Cache attachment bytes so we don't reload or read streams multiple times
        byte[] attachmentBytes = null;
        String attachmentName = null;
        MultipartFile attachment = request.getAttachment();
        boolean hasAttachment = attachment != null && !attachment.isEmpty();

        if (hasAttachment) {
            try {
                attachmentBytes = attachment.getBytes();
                attachmentName = attachment.getOriginalFilename();
                if (attachmentName == null || attachmentName.trim().isEmpty()) {
                    attachmentName = "attachment.pdf";
                }
                logger.info("Email batch contains attachment: {} ({} bytes)", attachmentName, attachmentBytes.length);
            } catch (Exception e) {
                logger.error("Failed to read uploaded attachment: {}", e.getMessage(), e);
                // We'll mark the entire batch as failed or send without attachment depending on severity,
                // but let's fail individual recipients with attachment load error to be safe.
                for (String email : recipients) {
                    summary.addStatus(new EmailStatus(email, "FAILED", "Failed to process attachment: " + e.getMessage()));
                }
                return summary;
            }
        }

        logger.info("Starting email sending loop for {} recipients. Subject: '{}'", recipients.size(), request.getSubject());

        for (String email : recipients) {
            try {
                sendSingleEmail(email, request.getSubject(), request.getBody(), hasAttachment, attachmentBytes, attachmentName);
                summary.addStatus(new EmailStatus(email, "SUCCESS", null));
                logger.info("Email sent successfully to {}", email);
            } catch (Exception e) {
                summary.addStatus(new EmailStatus(email, "FAILED", e.getMessage()));
                logger.error("Failed to send email to {}. Reason: {}", email, e.getMessage(), e);
            }
        }

        logger.info("Email sending loop finished. Total: {}, Success: {}, Failure: {}", 
                summary.getTotalCount(), summary.getSuccessCount(), summary.getFailureCount());

        return summary;
    }

    private void sendSingleEmail(String to, String subject, String body, boolean hasAttachment, byte[] attachmentBytes, String attachmentName) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        
        // Use true flag to indicate multipart message if attachment is present
        MimeMessageHelper helper = new MimeMessageHelper(message, hasAttachment, "UTF-8");
        
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body); // Simple text body. (Can be modified to helper.setText(body, true) if HTML support is desired)

        if (hasAttachment && attachmentBytes != null) {
            helper.addAttachment(attachmentName, new ByteArrayResource(attachmentBytes));
        }

        mailSender.send(message);
    }

    /**
     * Parsed recipients separated by newlines, commas, or semicolons.
     */
    private List<String> parseRecipients(String rawRecipients) {
        List<String> emails = new ArrayList<>();
        if (rawRecipients == null || rawRecipients.trim().isEmpty()) {
            return emails;
        }

        // Split by newlines, commas, or semicolons
        String[] tokens = rawRecipients.split("[\\n\\r,;]+");
        for (String token : tokens) {
            String trimmed = token.trim();
            // Basic email validation regex
            if (!trimmed.isEmpty() && trimmed.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                emails.add(trimmed);
            }
        }
        return emails;
    }
}
