package com.sunwai.auth;

import com.sunwai.user.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Spring Security UserDetails wrapper around the Sunwai User entity.
 *
 * Role → authority mapping (single granted authority per user):
 *   COMMITTEE → COMMITTEE
 *   HOD       → HOD
 *   ADMIN     → ADMIN
 *
 * The principal is stored in the SecurityContext so that every downstream
 * component (SecurityConfig, @PreAuthorize, controllers) uses the same
 * source of truth rather than raw HttpSession attributes.
 */
public class SunwaiUserDetails implements UserDetails {

    private final Long userId;
    private final String username;
    private final String passwordHash;
    private final String role;
    private final String displayName;
    private final boolean active;
    private final List<GrantedAuthority> authorities;

    public SunwaiUserDetails(User user) {
        this.userId       = user.getId();
        this.username     = user.getUsername();
        this.passwordHash = null; // never retained after authentication is established
        this.role         = user.getRole().toUpperCase();
        this.displayName  = user.getDisplayName();
        this.active       = user.isActive();
        this.authorities  = List.of(new SimpleGrantedAuthority(this.role));
    }

    // ── Custom accessors ────────────────────────────────────────────────────

    public Long getUserId()       { return userId; }
    public String getRole()       { return role; }
    public String getDisplayName(){ return displayName; }

    // ── UserDetails ─────────────────────────────────────────────────────────

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public String getPassword()  { return passwordHash; }
    @Override public String getUsername()  { return username; }

    // Active flag: inactive accounts cannot authenticate
    @Override public boolean isAccountNonExpired()    { return true; }
    @Override public boolean isAccountNonLocked()     { return true; } // lockout handled in AuthService
    @Override public boolean isCredentialsNonExpired(){ return true; }
    @Override public boolean isEnabled()              { return active; }
}
