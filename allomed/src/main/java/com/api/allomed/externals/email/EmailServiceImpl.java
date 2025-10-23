package com.api.allomed.externals.email;

import java.io.File;

import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class EmailServiceImpl implements EmailSender {

    private final JavaMailSender mailSender;

    public void sendEmail(String to, String email) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();            
            // Enable multipart mode by passing `true`
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "utf-8");
    
            helper.setText(email, true); // Set HTML content
            helper.setTo(to);
            helper.setSubject("Confirm your email");
            helper.setFrom("nazirmvuh69@gmail.com");
    
            // Attach inline image
            FileSystemResource res = new FileSystemResource(new File("src/main/resources/static/img/allomed.png"));
            helper.addInline("allomedLogo", res);
    
            mailSender.send(mimeMessage);
        } catch (MessagingException e) {
            throw new IllegalStateException("Failed to send email", e);
        }
    }
    
}
