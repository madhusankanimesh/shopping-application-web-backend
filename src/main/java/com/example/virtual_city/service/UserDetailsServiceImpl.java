package com.example.virtual_city.service;

import com.example.virtual_city.model.User;
import com.example.virtual_city.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;

@Service  // ✅ Registers this class as a Spring Bean
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // ✅ Assign adminId if missing (only applies to admins)
        if (user.getRole().getName().equals("ROLE_ADMIN") &&
                (user.getAdminId() == null || user.getAdminId().trim().isEmpty())) {
            String generatedAdminId = generateAdminId(user.getId());
            user.setAdminId(generatedAdminId);
            userRepository.save(user); // Save updated user with adminId
            System.out.println("✅ Assigned new adminId: " + generatedAdminId);
        }

        // Debug prints for development
        System.out.println("🔐 Loading user: " + user.getEmail());
        System.out.println("🔐 Password hash: " + user.getPassword());
        System.out.println("🔐 Role: " + (user.getRole() != null ? user.getRole().getName() : "No role"));

        return new UserDetailsImpl(user);
    }

    // ✅ Helper to generate a formatted adminId like AD0001, AD0010
    private String generateAdminId(Long id) {
        return "AD" + String.format("%04d", id); // AD0001, AD0002, ...
    }

    // Optional: If you ever need dynamic role authorities elsewhere
    private Collection<? extends GrantedAuthority> getAuthorities(User user) {
        if (user.getRole() == null) return Collections.emptyList();
        String roleName = user.getRole().getName();
        if (!roleName.startsWith("ROLE_")) {
            roleName = "ROLE_" + roleName;
        }
        return Collections.singletonList(new SimpleGrantedAuthority(roleName));
    }
}
