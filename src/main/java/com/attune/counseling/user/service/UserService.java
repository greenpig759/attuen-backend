package com.attune.counseling.user.service;

import com.attune.counseling.common.util.RedisUtil;
import com.attune.counseling.user.dto.UserCreateRequest;
import com.attune.counseling.user.entity.User;
import com.attune.counseling.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final String VERIFIED_KEY_SUFFIX = ":verified";
    private static final String VERIFIED_VALUE = "true";

    private final UserRepository userRepository;
    private final RedisUtil redisUtil;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Long signUp(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("이미 가입된 이메일입니다");
        }

        String isVerified = redisUtil.getData(request.getEmail() + VERIFIED_KEY_SUFFIX);
        if (isVerified == null || !isVerified.equals(VERIFIED_VALUE)) {
            throw new IllegalArgumentException("이메일 인증이 필요하거나 너무 오랜 시간이 지났습니다");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = request.toEntity(encodedPassword);
        return userRepository.save(user).getId();
    }
}
