package com.attune.counseling.mail.service;

import com.attune.counseling.user.repository.UserRepository;
import com.attune.counseling.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class MailService {

    private static final String VERIFIED_KEY_SUFFIX = ":verified";
    private static final String VERIFIED_VALUE = "true";

    private final RedisUtil redisUtil;
    private final UserRepository userRepository;
    private final JavaMailSender javaMailSender;

    // 인증 메일 보내기
    @Async // 비동기 처리
    public void sendAuthMail(String toEmail){
        // 1. 이미 가입된 이메일인지 확인
        if(userRepository.existsByEmail(toEmail)){
            throw new IllegalArgumentException("이미 가입된 이메일입니다");
        }

        // 2. 6자리의 랜덤 숫자 생성
        String authCode = createCode();

        // 3. 메일 세팅
        SimpleMailMessage emailForm = new SimpleMailMessage();
        emailForm.setTo(toEmail);
        emailForm.setSubject("[Auttne] 회원가입 인증 번호입니다");
        emailForm.setText("인증 번호는 " + authCode + " 입니다, 3분 안에 입력해주세요");

        // 4. 메일 발송
        javaMailSender.send(emailForm);

        // 5. Redis에 이메일을 Key로 인증번호를 Value로 저장하고 3분동안만 저장
        redisUtil.setDataExpire(toEmail, authCode, 3);
    }

    // 사용자가 입력한 번호가 맞는지 검증하기(일치하면 증명서 생성)
    public boolean verifyAuthCode(String email, String authCode){
        String codeFoundByEmail = redisUtil.getData(email);

        if(codeFoundByEmail == null){
            return false;
        }

        // 일치하면 증명서 발급(10분)
        if(codeFoundByEmail.equals(authCode)){
            // 기존의 인증번호는 삭제
            redisUtil.deleteData(email);
            // 새로운 합격 증명서 발급
            redisUtil.setDataExpire(email + VERIFIED_KEY_SUFFIX, VERIFIED_VALUE, 10);
            return true;
        }

        return false;
    }

    // 랜덤 6자리 숫자 생성 메서드
    private String createCode(){
        SecureRandom secureRandom = new SecureRandom(); // Random보다 더 좋은 보안
        StringBuilder key = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            key.append(secureRandom.nextInt(10));  // 0~9
        }
        return key.toString();
    }
}
