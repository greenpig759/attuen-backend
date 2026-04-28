package com.attune.counseling.auth.service;

import com.attune.counseling.auth.dto.TokenResponse;
import com.attune.counseling.auth.util.JwtUtil;
import com.attune.counseling.common.util.RedisUtil;
import com.attune.counseling.user.dto.LoginRequest;
import com.attune.counseling.user.entity.User;
import com.attune.counseling.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String REFRESH_TOKEN_SUFFIX = ":refresh_token";

    @Value("${jwt.refresh_token_validity_time}")
    private Long refreshTokenValidityTime;

    private final UserRepository userRepository;
    private final RedisUtil redisUtil;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("이메일 또는 비밀번호가 일치하지 않습니다"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("이메일 또는 비밀번호가 일치하지 않습니다");
        }

        String accessToken = jwtUtil.createAccessToken(user.getId(), "ROLE_" + user.getRole().name());
        String refreshToken = jwtUtil.createRefreshToken(user.getId(), "ROLE_" + user.getRole().name());

        redisUtil.setDataExpireWithMillis(user.getId() + REFRESH_TOKEN_SUFFIX, refreshToken, refreshTokenValidityTime);

        return new TokenResponse(accessToken, refreshToken);
    }

    @Transactional
    public TokenResponse reissue(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new IllegalArgumentException("유효하지 않거나 만료된 리프레시 토큰입니다");
        }

        Long userId = jwtUtil.getIdFromToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않은 유저입니다"));

        String savedRefreshToken = redisUtil.getData(user.getId() + REFRESH_TOKEN_SUFFIX);
        if (savedRefreshToken == null || !savedRefreshToken.equals(refreshToken)) {
            throw new IllegalArgumentException("로그아웃 혹은 만료된 상태입니다");
        }

        String accessToken = jwtUtil.createAccessToken(user.getId(), "ROLE_" + user.getRole().name());
        String newRefreshToken = jwtUtil.createRefreshToken(user.getId(), "ROLE_" + user.getRole().name());

        redisUtil.setDataExpireWithMillis(user.getId() + REFRESH_TOKEN_SUFFIX, newRefreshToken, refreshTokenValidityTime);

        return new TokenResponse(accessToken, newRefreshToken);
    }

    @Transactional
    public void logout(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new IllegalArgumentException("유효하지 않거나 만료된 토큰입니다");
        }

        Long userId = jwtUtil.getIdFromToken(refreshToken);
        redisUtil.deleteData(userId + REFRESH_TOKEN_SUFFIX);
    }
}
