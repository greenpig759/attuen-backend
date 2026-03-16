package com.attune.counseling.user.service;

import com.attune.counseling.jwt.dto.ReissueRequest;
import com.attune.counseling.jwt.dto.TokenResponse;
import com.attune.counseling.user.dto.LoginRequest;
import com.attune.counseling.user.dto.UserCreateRequest;
import com.attune.counseling.user.entity.User;
import com.attune.counseling.user.repository.UserRepository;
import com.attune.counseling.util.JwtUtil;
import com.attune.counseling.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CookieValue;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final String VERIFIED_KEY_SUFFIX = ":verified";
    private static final String VERIFIED_VALUE = "true";
    private static final String REFRESH_TOKEN_SUFFIX = ":refresh_token";

    @Value("${jwt.refresh_token_validity_time}")
    private Long refreshTokenValidityTime;

    private final UserRepository userRepository;
    private final RedisUtil redisUtil;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional // 문제가 생기면 알아서 작업 전으로 롤백
    public Long signUp(UserCreateRequest request) {

        // 1. DB 중복 없을지 확인
        if(userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("이미 가입된 이메일입니다");
        }

        // 2. 이메일 인증 확인
        String isVerified = redisUtil.getData(request.getEmail() + VERIFIED_KEY_SUFFIX);

        if(isVerified == null || !isVerified.equals(VERIFIED_VALUE)) {
            throw new IllegalArgumentException("이메일 인증이 필요하거나 너무 오랜 시간이 지났습니다");
        }

        // 3. 패스워드 암호화(Bcrypt 사용)
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // 4. DB에 저장
        User user = request.toEntity(encodedPassword);
        User saveUser = userRepository.save(user);

        // 5. 저장된 회원의 PK 반환
        return saveUser.getId();
    }

    @Transactional(readOnly = true) // 읽기 전용
    public TokenResponse login(LoginRequest request) {
        // 1. 이메일 검증
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("이메일 또는 비밀번호가 일치하지 않습니다"));

        // 2. 비밀번호 검증
        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("이메일 또는 비밀번호가 일치하지 않습니다");
        }

        // 3. 검증 완료 시 토큰 생성
        String accessToken = jwtUtil.createAccessToken(user.getId(), "ROLE_" + user.getRole().name());
        String refreshToken = jwtUtil.createRefreshToken(user.getId(), "ROLE_" + user.getRole().name());

        // 4. 리프레시 토큰의 경우 Redis에 저장
        redisUtil.setDataExpireWithMillis(user.getId() + REFRESH_TOKEN_SUFFIX, refreshToken, refreshTokenValidityTime);

        // 5. 토큰 반환
        return new TokenResponse(accessToken, refreshToken);
    }

    @Transactional
    public TokenResponse reissue(String refreshToken) {

        // 토큰이 유효한지 검사
        if(!jwtUtil.validateToken(refreshToken)) {
            throw new IllegalArgumentException("유효하지 않거나 만료된 리프레시 토큰입니다");
        }

        // DB에서 유저 데이터 확인
        Long userId = jwtUtil.getIdFromToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않은 유저입니다"));

        // 레디스 저장 여부 확인
        String savedRefreshToken = redisUtil.getData(user.getId() + REFRESH_TOKEN_SUFFIX);
        if(savedRefreshToken == null || !savedRefreshToken.equals(refreshToken)) {
            throw new IllegalArgumentException("로그아웃 혹은 만료된 상태입니다");
        }

        // 검증 완료시 새로운 토큰 발급
        String accessToken = jwtUtil.createAccessToken(user.getId(), "ROLE_" + user.getRole().name());
        String newRefreshToken = jwtUtil.createRefreshToken(user.getId(), "ROLE_" + user.getRole().name());

        // 레디스 장부 업데이트
        redisUtil.setDataExpireWithMillis(user.getId() + REFRESH_TOKEN_SUFFIX, newRefreshToken, refreshTokenValidityTime);

        // 새 토큰 반환
        return new TokenResponse(accessToken, newRefreshToken);
    }

    @Transactional
    public void logout(String refreshToken) {

        // 토큰이 유효한지 검사
        if(!jwtUtil.validateToken(refreshToken)) {
            throw new IllegalArgumentException("유효하지 않거나 만료된 토큰입니다");
        }

        // 토큰에서 pk 추출
        Long userId = jwtUtil.getIdFromToken(refreshToken);

        // 레디스에서 해당 유저 토큰 삭제
        redisUtil.deleteData(userId + REFRESH_TOKEN_SUFFIX);

    }
}
