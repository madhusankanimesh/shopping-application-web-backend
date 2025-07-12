package com.example.virtual_city.service;

import com.example.virtual_city.dto.NotificationMessage;
import com.example.virtual_city.model.User;
import com.example.virtual_city.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    private final JavaMailSender mailSender;
    private final UserRepository userRepository; // ✅ Injected

    public EmailService(JavaMailSender mailSender, UserRepository userRepository) {
        this.mailSender = mailSender;
        this.userRepository = userRepository;
    }

    public void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(message);
            logger.info("Email sent to {}", to);
        } catch (MessagingException e) {
            logger.error("Failed to send email to {}: {}", to, e.getMessage());
            throw new RuntimeException("Failed to send email", e);
        }
    }

    public void sendAdminInvitationEmail(User admin) {
        if (admin.getEmail() == null || admin.getName() == null) {
            throw new IllegalArgumentException("Admin email or name is null");
        }

        String subject = "VirtualCity Admin Panel - Set Your Password";
        String setPasswordLink = "http://localhost:3000/set-password?email=" + admin.getEmail();

        String body =
                "<html>" +
                        "<body>" +
                        "<h2 style='color:#4B0082;'>Welcome to VirtualCity Admin Panel</h2>" +
                        "<p>Hello <strong>" + admin.getName() + "</strong>,</p>" +
                        "<p>You have been invited to join as an Admin.</p>" +
                        "<p>Please click the button below to set your password:</p>" +
                        "<a href='" + setPasswordLink + "' target='_blank' " +
                        "style='display:inline-block;padding:10px 20px;margin-top:10px;" +
                        "background-color:#5A31F5;color:#fff;border-radius:5px;text-decoration:none;font-weight:bold;'>Set Password</a>" +
                        "<p style='margin-top:20px;'>If you did not expect this email, please ignore it.</p>" +
                        "</body>" +
                        "</html>";

        sendEmail(admin.getEmail(), subject, body);
    }

    public void sendAdminResetPasswordEmail(User admin) {
        if (admin.getEmail() == null || admin.getName() == null) {
            throw new IllegalArgumentException("Admin email or name is null");
        }

        String subject = "VirtualCity Admin Panel - Reset Your Password";
        String resetLink = "http://localhost:3000/set-password?email=" + admin.getEmail();

        String body =
                "<html>" +
                        "<body>" +
                        "<h2 style='color:#4B0082;'>Password Reset</h2>" +
                        "<p>Hello <strong>" + admin.getName() + "</strong>,</p>" +
                        "<p>Your Super Admin has triggered a password reset for your account.</p>" +
                        "<p>Please click the button below to reset your password:</p>" +
                        "<a href='" + resetLink + "' target='_blank' " +
                        "style='display:inline-block;padding:10px 20px;margin-top:10px;" +
                        "background-color:#5A31F5;color:#fff;border-radius:5px;text-decoration:none;font-weight:bold;'>Reset Password</a>" +
                        "<p style='margin-top:20px;'>If you did not expect this email, you may ignore it.</p>" +
                        "</body>" +
                        "</html>";

        sendEmail(admin.getEmail(), subject, body);
    }

    public void sendAdminModuleChangeNotification(User admin, List<String> oldModules, List<String> newModules) {
        if (admin.getEmail() == null || admin.getName() == null) {
            throw new IllegalArgumentException("Admin email or name is null");
        }

        String subject = "VirtualCity Admin Panel - Access Modules Updated";

        String body =
                "<html>" +
                        "<body>" +
                        "<h2 style='color:#4B0082;'>Your Access Modules Have Been Updated</h2>" +
                        "<p>Hello <strong>" + admin.getName() + "</strong>,</p>" +
                        "<p>Your Super Admin has updated your module access rights.</p>" +
                        "<p><strong>Previous Modules:</strong> " + String.join(", ", oldModules) + "</p>" +
                        "<p><strong>New Modules:</strong> " + String.join(", ", newModules) + "</p>" +
                        "<p style='margin-top:20px;'>If you have any questions, please contact support.</p>" +
                        "</body>" +
                        "</html>";

        sendEmail(admin.getEmail(), subject, body);
    }

    // ✅ Send OTP email for forgot password
    public void sendOtpEmail(String toEmail, String otp) {
        String subject = "VirtualCity OTP Verification";

        String body =
                "<html>" +
                        "<body>" +
                        "<h2 style='color:#4B0082;'>Your OTP Code</h2>" +
                        "<p>Hello,</p>" +
                        "<p>Use the following One-Time Password (OTP) to reset your password:</p>" +
                        "<h3 style='color:#5A31F5;'>" + otp + "</h3>" +
                        "<p>This OTP is valid for 5 minutes.</p>" +
                        "<p>If you didn’t request this, please ignore this email.</p>" +
                        "</body>" +
                        "</html>";

        sendEmail(toEmail, subject, body);
    }

    // ✅ NEW: Notify Super Admin about admin profile updates (name/photo/password)
    public void sendNotificationToSuperAdmin(NotificationMessage message) {
        List<User> superAdmins = userRepository.findAll().stream()
                .filter(user -> user.getRole().getName().equals("ROLE_SUPER_ADMIN"))
                .toList();

        for (User superAdmin : superAdmins) {
            sendEmail(superAdmin.getEmail(), message.getTitle(), message.getMessage());
        }
    }
}
