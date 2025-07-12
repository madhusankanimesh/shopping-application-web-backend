package com.example.virtual_city.service;

import com.example.virtual_city.dto.CreateAdminRequest;
import com.example.virtual_city.dto.AdminResponseDTO;
import com.example.virtual_city.dto.UpdateAdminRequestDTO;
import com.example.virtual_city.model.AdminStatus;
import com.example.virtual_city.model.Role;
import com.example.virtual_city.model.User;
import com.example.virtual_city.repository.RoleRepository;
import com.example.virtual_city.repository.UserRepository;
import com.example.virtual_city.dto.NotificationMessage;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuthService authService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final SimpMessagingTemplate messagingTemplate;

    private static final String DEFAULT_PROFILE_PIC_URL = "/avatar.png"; // ⚠️ Use full URL in prod if needed

    public List<AdminResponseDTO> getAllAdmins(String search, String role, String status, String category) {
        List<User> users = userRepository.findAll();

        return users.stream()
                .filter(user -> user.getRole().getName().equals("ROLE_ADMIN"))
                .filter(user -> {
                    if (search == null || search.isBlank()) return true;
                    String s = search.toLowerCase();
                    return user.getName().toLowerCase().contains(s)
                            || user.getEmail().toLowerCase().contains(s)
                            || (user.getAdminId() != null && user.getAdminId().toLowerCase().contains(s));
                })
                .filter(user -> role == null || user.getRole().getName().equalsIgnoreCase(role))
                .filter(user -> status == null || user.getStatus().name().equalsIgnoreCase(status))
                .filter(user -> {
                    if (category == null || category.isBlank()) return true;
                    return user.getAllowedModules().stream().anyMatch(cat -> cat.equalsIgnoreCase(category));
                })
                .map(AdminResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public AdminResponseDTO getAdminById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin not found with ID: " + id));

        if (!user.getRole().getName().equals("ROLE_ADMIN")) {
            throw new RuntimeException("User is not an admin");
        }

        return AdminResponseDTO.fromEntity(user);
    }

    public void createAdmin(CreateAdminRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Admin already exists");
        }

        Role role = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("Admin role not found"));

        User newAdmin = new User();
        newAdmin.setEmail(request.getEmail());
        newAdmin.setName(request.getName());
        newAdmin.setPassword(passwordEncoder.encode("TEMPORARY"));
        newAdmin.setRole(role);
        newAdmin.setSuperAdmin(false);
        newAdmin.setStatus(AdminStatus.PENDING);
        newAdmin.setAllowedModules(request.getAllowedModules());
        newAdmin.setCreatedAt(LocalDateTime.now());

        // ✅ Set default profile picture if none set
        newAdmin.setProfilePictureUrl(DEFAULT_PROFILE_PIC_URL);

        userRepository.save(newAdmin);
        emailService.sendAdminInvitationEmail(newAdmin);
    }

    public void updateAdmin(Long adminId, UpdateAdminRequestDTO dto) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found with ID: " + adminId));

        boolean nameChanged = false;
        boolean photoChanged = false;
        boolean passwordChanged = false;

        if (dto.getName() != null && !dto.getName().equals(admin.getName())) {
            admin.setName(dto.getName());
            nameChanged = true;
        }

        if (dto.getStatus() != null) {
            admin.setStatus(AdminStatus.valueOf(dto.getStatus().toUpperCase()));
        }

        if (dto.getRole() != null) {
            Role role = roleRepository.findByName(dto.getRole())
                    .orElseThrow(() -> new RuntimeException("Invalid role: " + dto.getRole()));
            admin.setRole(role);
        }

        if (dto.getAllowedModules() != null) {
            List<String> oldModules = admin.getAllowedModules();
            List<String> newModules = dto.getAllowedModules();

            if (!newModules.equals(oldModules)) {
                admin.setAllowedModules(newModules);
                emailService.sendAdminModuleChangeNotification(admin, oldModules, newModules);

                NotificationMessage notification = new NotificationMessage(
                        "Access Control Updated",
                        "Your access permissions have been modified by the Super Admin.",
                        "system",
                        LocalDateTime.now().toString()
                );

                messagingTemplate.convertAndSendToUser(
                        admin.getAdminId(),
                        "/admin",
                        notification
                );
            }
        }

        if (dto.getPassword() != null && dto.getOldPassword() != null) {
            if (!passwordEncoder.matches(dto.getOldPassword(), admin.getPassword())) {
                throw new RuntimeException("Incorrect current password");
            }
            admin.setPassword(passwordEncoder.encode(dto.getPassword()));
            passwordChanged = true;
        }

        if (dto.getPhoto() != null && !dto.getPhoto().equals(admin.getProfilePictureUrl())) {
            admin.setProfilePictureUrl(dto.getPhoto());
            photoChanged = true;
        }

        userRepository.save(admin);

        if (nameChanged || photoChanged || passwordChanged) {
            NotificationMessage notification = new NotificationMessage();
            notification.setTitle("Admin Profile Updated");
            notification.setMessage("Admin '" + admin.getName() + "' updated their profile.");
            notification.setTargetAdminId(admin.getAdminId());
            notification.setMetadata(java.util.Map.of(
                    "nameChanged", String.valueOf(nameChanged),
                    "photoChanged", String.valueOf(photoChanged),
                    "passwordChanged", String.valueOf(passwordChanged)
            ));

            List<User> superAdmins = userRepository.findAll().stream()
                    .filter(user -> user.getRole().getName().equals("ROLE_SUPER_ADMIN"))
                    .toList();

            for (User superAdmin : superAdmins) {
                messagingTemplate.convertAndSendToUser(
                        superAdmin.getAdminId(),
                        "/admin",
                        notification
                );
            }

            emailService.sendNotificationToSuperAdmin(notification);
        }
    }

    public void resetAdminPassword(Long adminId, String superAdminEmail, String superAdminPassword) {
        boolean isValid = authService.validateSuperAdminPassword(superAdminEmail, superAdminPassword);
        if (!isValid) {
            throw new RuntimeException("Super Admin password is incorrect.");
        }

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found with ID: " + adminId));

        if (!admin.getRole().getName().equals("ROLE_ADMIN")) {
            throw new RuntimeException("Target user is not an admin.");
        }

        String tempPassword = "Temp@1234";
        admin.setPassword(passwordEncoder.encode(tempPassword));
        admin.setStatus(AdminStatus.PENDING);
        userRepository.save(admin);

        emailService.sendAdminResetPasswordEmail(admin);
    }
}
