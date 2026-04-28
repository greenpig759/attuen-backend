package com.attune.counseling.user.service;

import com.attune.counseling.user.dto.UserCreateRequest;
import com.attune.counseling.user.entity.User;
import com.attune.counseling.user.repository.UserRepository;
import com.attune.counseling.common.util.RedisUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.sql.Struct;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    private static final String VERIFIED_KEY_SUFFIX = ":verified";
    private static final String VERIFIED_VALUE = "true";

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RedisUtil redisUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("회원가입 실패 테스트 - 이미 가입된 이메일인 경우")
    void signUp_fail_duplicateEmail() {
        UserCreateRequest request = new UserCreateRequest("test@email.com", "password", "username");

        given(userRepository.existsByEmail(request.getEmail())).willReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.signUp(request);
        });

        assertEquals("이미 가입된 이메일입니다", exception.getMessage());
    }

    @Test
    @DisplayName("회원가입 성공 테스트")
    void signUp_success() {
        UserCreateRequest request = new UserCreateRequest("test@email.com", "password", "username");

        // 통과 조건 세팅
        given(userRepository.existsByEmail(request.getEmail())).willReturn(false);
        given(redisUtil.getData(request.getEmail() + VERIFIED_KEY_SUFFIX)).willReturn(VERIFIED_VALUE);

        // 비밀번호 암호화 세팅
        String fakeEncodedPassword = "encodedPassword";
        given(passwordEncoder.encode(request.getPassword())).willReturn(fakeEncodedPassword);

        // 목업 Entity 준비
        User mockUser = request.toEntity(fakeEncodedPassword);
        given(userRepository.save(any(User.class))).willReturn(mockUser);

        Long UserId = userService.signUp(request);

        // 1. 결과 검증
        assertEquals(mockUser.getId(), UserId);
        // 2. 저장 횟수 확인
        verify(userRepository, times(1)).save(any(User.class));
    }
}
