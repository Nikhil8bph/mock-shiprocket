package com.woodmistri.shiprocketmock.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class AuthUserPrincipal implements UserDetails {

    private final Long userId;
    private final Long companyId;
    private final String companyName;
    private final String email;
    private final String fullName;
    private final String rawToken;

    public AuthUserPrincipal(Long userId, Long companyId, String companyName, String email, String fullName, String rawToken) {
        this.userId = userId;
        this.companyId = companyId;
        this.companyName = companyName;
        this.email = email;
        this.fullName = fullName;
        this.rawToken = rawToken;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return email;
    }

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

    @Override
    public boolean isEnabled() {
        return true;
    }
}
