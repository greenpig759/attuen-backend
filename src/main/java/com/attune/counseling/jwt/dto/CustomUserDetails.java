package com.attune.counseling.jwt.dto;


import com.attune.counseling.user.entity.User;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

@Getter
@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {

    private final User user;

    // 토큰에 필요한 pk 추출
    public Long getId() {
        return user.getId();
    }

    // 권한 설정
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE" + user.getRole().name()));
    }

    // getPassword
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    // getUsername
    @Override
    public String getUsername() {
        return user.getEmail();
    }

    // 계정 잠금/만료 여부, 당장은 전부 true(정상)로 설정
    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
