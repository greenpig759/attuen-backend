package com.attune.counseling.jwt.service;

import com.attune.counseling.jwt.dto.CustomUserDetails;
import com.attune.counseling.user.entity.User;
import com.attune.counseling.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    // DB를 조회하여 유저가 맞는지 확인

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // DB에서 이메일로 사용자를 탐색
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("해당 이메일을 가진 사용자가 없습니다"));

        // DB에서 사용자를 찾았다면 CustomUserDetails 리턴
        return new CustomUserDetails(user);
    }
}
