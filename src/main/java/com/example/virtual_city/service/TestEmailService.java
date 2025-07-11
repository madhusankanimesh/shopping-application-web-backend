package com.example.virtual_city.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class TestEmailService implements CommandLineRunner {

    @Autowired
    private JavaMailSender mailSender;

    @Override
    public void run(String... args) {
        String to = "test@example.com"; // 🔁 Change to your test email
        String subject = "✅ Virtual City Startup Test Email";
        String body = "This is a test email sent automatically when the server starts.";

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            System.out.println("📧 Test email sent successfully to " + to);
        } catch (Exception e) {
            System.err.println("❌ Failed to send test email: " + e.getMessage());
        }
    }
}
