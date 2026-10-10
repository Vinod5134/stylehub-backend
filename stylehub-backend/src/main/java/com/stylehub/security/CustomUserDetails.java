package com.stylehub.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.stylehub.entity.User;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {

    private final User user;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        // Spring Security's hasRole('ADMIN') automatically prepends ROLE_
        // So we store the raw enum name: ROLE_ADMIN → hasRole('ADMIN') checks for ROLE_ADMIN ✓
        return List.of(new SimpleGrantedAuthority(user.getRole().getRoleName().name()));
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
    public boolean isAccountNonExpired() {

        return user.getAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {

        return user.getAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {

        return user.getCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {

        return user.getEnabled();
    }

    public User getUser() {

        return user;
    }

}
