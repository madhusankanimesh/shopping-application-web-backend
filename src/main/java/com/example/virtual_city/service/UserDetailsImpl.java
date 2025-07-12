package com.example.virtual_city.service;

import com.example.virtual_city.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

public class UserDetailsImpl implements UserDetails {

    private final User user;

    public UserDetailsImpl(User user) {
        this.user = user;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String roleName = user.getRole().getName();
        if (!roleName.startsWith("ROLE_")) {
            roleName = "ROLE_" + roleName;
        }
        return Collections.singletonList(new SimpleGrantedAuthority(roleName));
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // You can implement expiration logic if needed
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // You can implement lock logic if needed
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // You can implement credential expiration if needed
    }

    @Override
    public boolean isEnabled() {
        String role = user.getRole().getName();
        // Only check AdminStatus for admin/super_admin
        if (role.equalsIgnoreCase("ROLE_ADMIN") || role.equalsIgnoreCase("ROLE_SUPER_ADMIN")) {
            return user.getStatus() != null &&
                    user.getStatus().name().equalsIgnoreCase("ACTIVE");
        }
        // Buyer/Seller and other roles assumed enabled
        return true;
    }
}
