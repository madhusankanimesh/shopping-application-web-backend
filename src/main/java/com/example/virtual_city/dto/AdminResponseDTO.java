package com.example.virtual_city.dto;

import com.example.virtual_city.model.User;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AdminResponseDTO {
    private Long id;
    private String adminId;
    private String name;
    private String email;
    private String photo;
    private String role;
    private String status;
    private String lastLogin;
    private LocalDateTime createdAt;

    // 🔁 Rename this field to match frontend expectation
    private List<String> allowedModules;

    public static AdminResponseDTO fromEntity(User user) {
        AdminResponseDTO dto = new AdminResponseDTO();
        dto.setId(user.getId());
        dto.setAdminId(user.getAdminId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());

        // ✅ Fix: use profilePictureUrl instead of missing getPhoto()
        dto.setPhoto(user.getProfilePictureUrl() != null
                ? user.getProfilePictureUrl()
                : "https://i.pravatar.cc/150?u=" + user.getEmail());

        dto.setRole(user.getRole().getName());
        dto.setStatus(user.getStatus().name());

        // ✅ Convert LocalDateTime to String for consistency
        dto.setLastLogin(user.getLastLogin() != null
                ? user.getLastLogin().toString()
                : null);

        dto.setCreatedAt(user.getCreatedAt());
        dto.setAllowedModules(user.getAllowedModules() != null
                ? user.getAllowedModules()
                : List.of());

        return dto;
    }
}
