package com.youngchan.documentmanagement.security;

import com.youngchan.documentmanagement.entity.User;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails{

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    //로그인 아이디의 반환
    @Override
    public String getUsername() {
        return user.getLoginId();
    }

    @Override
    public @Nullable String getPassword() {
        return user.getPasswordHash();
    }

    //유저의 상태가 "ACTIVE"이면 true 반환
    @Override
    public boolean isEnabled() {
        return "ACTIVE".equals(user.getStatus());
    }


    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }
}
