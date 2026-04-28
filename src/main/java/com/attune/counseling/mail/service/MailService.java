package com.attune.counseling.mail.service;

import com.attune.counseling.common.util.RedisUtil;
import com.attune.counseling.user.repository.UserRepository;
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

    @Async
    public void sendAuthMail(String toEmail) {
        if (userRepository.existsByEmail(toEmail)) {
            throw new IllegalArgumentException("이미 가입된 이메일입니다");
        }

        String authCode = createCode();

        SimpleMailMessage emailForm = new SimpleMailMessage();
        emailForm.setTo(toEmail);
        emailForm.setSubject("[Attune] 회원가입 인증 번호입니다");
        emailForm.setText("인증 번호는 " + authCode + " 입니다, 3분 안에 입력해주세요");

        javaMailSender.send(emailForm);
        redisUtil.setDataExpire(toEmail, authCode, 3);
    }

    public boolean verifyAuthCode(String email, String authCode) {
        String codeFoundByEmail = redisUtil.getData(email);

        if (codeFoundByEmail == null) {
            return false;
        }

        if (codeFoundByEmail.equals(authCode)) {
            redisUtil.deleteData(email);
            redisUtil.setDataExpire(email + VERIFIED_KEY_SUFFIX, VERIFIED_VALUE, 10);
            return true;
        }

        return false;
    }

    private String createCode() {
        SecureRandom secureRandom = new SecureRandom();
        StringBuilder key = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            key.append(secureRandom.nextInt(10));
        }
        return key.toString();
    }
}
