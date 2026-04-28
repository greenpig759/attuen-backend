package com.attune.counseling.mail.service;

import com.attune.counseling.user.repository.UserRepository;
import com.attune.counseling.common.util.RedisUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class MailServiceTest {

    private static final String VERIFIED_KEY_SUFFIX = ":verified";
    private static final String VERIFIED_VALUE = "true";

    @InjectMocks // 테스트 할 핵심 로직
    private MailService mailService;

    @Mock
    private RedisUtil redisUtil;

    @Mock
    private UserRepository userRepository;

    @Test
    @DisplayName("인증 메일 발송 실패 테스트 - 이미 가입된 이메일인 경우")
    void sendAuthMail_fail_alreadExists(){
        String email = "test@email.com";

        // 이메일이 이미 존제한다고 반환
        given(userRepository.existsByEmail(email)).willReturn(true);

        // when & then (실행 및 예외 검증)
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            mailService.sendAuthMail(email);
        });

        assertEquals("이미 가입된 이메일입니다", exception.getMessage()); // 예외 메세지 일치 확인
    }

    @Test
    @DisplayName("인증 번호 검증 성공 테스트 - 번호가 일치하면 합격")
    void verifyAuthCode_successs(){
        String email = "test@email.com";
        String AuthCode = "123456";

        // 사전에 설정한 인증코드 반환
        given(redisUtil.getData(email)).willReturn(AuthCode);

        boolean result = mailService.verifyAuthCode(email, AuthCode);

        // 결과 확인
        // 1. 결과가 true로 잘 나왔는지
        assertTrue(result);

        // 2. 키값 삭제, 저장 결과, 횟수 확인하기
        verify(redisUtil, times(1)).deleteData(email);
        verify(redisUtil, times(1)).setDataExpire(email + VERIFIED_KEY_SUFFIX, VERIFIED_VALUE, 10);
    }
}
