package com.appstrange.demoapp.auth.service;

import com.appstrange.demoapp.auth.database.entity.User;
import lombok.Builder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.stream.Collectors;

@Builder
public class SecurityUser implements UserDetails {
    private final User user;

    public SecurityUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return this.user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // o personalizza se hai questa logica
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // o personalizza
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // o personalizza
    }

    @Override
    public boolean isEnabled() {
        return user.getEnabled();
    }
}
