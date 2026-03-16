package com.attune.counseling.mail.controller;

import com.attune.counseling.mail.dto.EmailSendRequest;
import com.attune.counseling.mail.dto.EmailVerifyRequest;
import com.attune.counseling.mail.service.MailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mail")
@RequiredArgsConstructor
public class MailController {

    private final MailService mailService;

    // 인증 메일 발송 API
    @PostMapping("/send")
    public ResponseEntity<String> sendMail(@RequestBody EmailSendRequest request){
        mailService.sendAuthMail(request.getEmail());
        return ResponseEntity.ok().body(request.getEmail() + "메일로 확인 코드를 보냈습니다, 3분 안에 확인해 주세요");
    }

    // 인증 번호 검증 API
    @PostMapping("/verify")
    public ResponseEntity<String> verifyMail(@RequestBody EmailVerifyRequest request){
        boolean isVerified = mailService.verifyAuthCode(request.getEmail(), request.getCode());

        if(isVerified){
            return ResponseEntity.ok("인증 성공!");
        }else{
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("잘못된 인증번호거나 3분이 지났습니다");
        }
    }
}
