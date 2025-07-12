package com.example.virtual_city.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String name;

    private String password;

    // ✅ Role is a relation (not enum)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    private boolean enabled = true;

    // 🛡️ Admin-specific fields
    private String adminId;

    @Enumerated(EnumType.STRING)
    private AdminStatus status;  // ACTIVE, PENDING, REJECTED

    private boolean isSuperAdmin = false;

    @ElementCollection
    private List<String> allowedModules = new ArrayList<>();

    private LocalDateTime createdAt;

    // ⏱️ Track last login for all users
    private LocalDateTime lastLogin;

    // 👤 Buyer/Seller-specific fields
    private String profilePictureUrl;

    @ElementCollection
    private List<String> addresses = new ArrayList<>();

    // ⚠️ Optional manual getters/setters if Lombok fails
    public String getEmail() { return email; }
    public String getName() { return name; }
    public Role getRole() { return role; }
    public String getPassword() { return password; }

    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(Role role) { this.role = role; }
    public void setName(String name) { this.name = name; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
}
