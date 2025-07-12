package com.example.virtual_city.service;

import com.example.virtual_city.dto.ForgotPasswordRequest;
import com.example.virtual_city.dto.RegisterRequest;
import com.example.virtual_city.model.AdminStatus;
import com.example.virtual_city.model.Role;
import com.example.virtual_city.model.User;
import com.example.virtual_city.repository.RoleRepository;
import com.example.virtual_city.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public String registerUser(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered.");
        }

        Role role = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new RuntimeException("Role not found: " + request.getRole()));

        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());

        // Only admins have adminStatus & modules
        if (role.getName().equals("ROLE_ADMIN")) {
            user.setStatus(AdminStatus.ACTIVE);
            user.setSuperAdmin(false);
        }

        userRepository.save(user);
        return "User registered successfully!";
    }

    public String sendOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String otp = generateOtp();
        emailService.sendOtpEmail(email, otp);
        user.setPassword(passwordEncoder.encode(otp)); // Temporarily set OTP as password
        userRepository.save(user);

        return "OTP sent to email.";
    }

    public boolean resetPasswordWithOtp(String email, String otp, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(otp, user.getPassword())) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }

    // ✅ Validate super admin credentials
    public boolean validateSuperAdminPassword(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        if (!user.getRole().getName().equals("ROLE_SUPER_ADMIN")) {
            return false;
        }

        return passwordEncoder.matches(password, user.getPassword());
    }

    // 🔐 OTP generation logic
    private String generateOtp() {
        int length = 6;
        String digits = "0123456789";
        Random random = new Random();
        StringBuilder otp = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            otp.append(digits.charAt(random.nextInt(digits.length())));
        }
        return otp.toString();
    }
}
