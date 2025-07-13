package com.example.virtual_city.service;

import com.example.virtual_city.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Wraps our User entity for Spring Security.
 */
public class UserDetailsImpl implements UserDetails {
    private final User user;

    public UserDetailsImpl(User user) {
        this.user = user;
    }

    /**
     * Authorities are built from the User's role.
     * Prefix "ROLE_" to match Spring Security conventions.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String roleName = user.getRole().getName();
        if (!roleName.startsWith("ROLE_")) {
            roleName = "ROLE_" + roleName;
        }
        return Collections.singletonList(new SimpleGrantedAuthority(roleName));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    // These can be customized if you track account status; defaulting to true.
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // Use the User.enabled field to drive this
    @Override
    public boolean isEnabled() {
        return user.isEnabled();
    }

    /**
     * Expose the underlying User entity if needed elsewhere.
     */
    public User getUser() {
        return user;
    }
}
