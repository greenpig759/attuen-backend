package com.attune.counseling.user.controller;

import com.attune.counseling.jwt.dto.ReissueRequest;
import com.attune.counseling.jwt.dto.TokenResponse;
import com.attune.counseling.user.dto.LoginRequest;
import com.attune.counseling.user.dto.UserCreateRequest;
import com.attune.counseling.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // 회원가입 컨트롤러
    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody UserCreateRequest request){
        // 1. 서비스 로직 실행
        userService.signUp(request);

        // 2. 성공 시 201 Created 상태 코드, 메시지 반환
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("회원가입이 완료되었습니다.");
    }

    // 로그인 컨트롤러
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request){
        TokenResponse tokenResponse = userService.login(request);

        // 엑세스 토큰 헤더에 담기
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponse.getAccessToken());

        // 리프레시 토큰은 쿠키에 담기
        ResponseCookie cookie = ResponseCookie.from("refreshToken", tokenResponse.getRefreshToken())
                .httpOnly(true) // 오직 HTTP 통신에만 사용 -> 프론트엔드에서 쉽게 볼 수 없다
                .secure(false) // 추후 HTTPS 적용 후 true로 변경 -> HTTPS에서만 보낼 수 있게 설정
                .path("/") // 모든 주소에서 사용 가능
                .maxAge(14 * 24 * 60 * 60) // 수명 설정
                .build();

        headers.add(HttpHeaders.SET_COOKIE, cookie.toString());

        // 클라이언트에 리턴
        return ResponseEntity.ok()
                .headers(headers)
                .body("로그인 성공");
    }

    // 토큰 재발급 컨트롤러
    @PostMapping("/reissue")
    public ResponseEntity<?> reissue(@CookieValue(value = "refreshToken", required = false) String refreshToken){
        if (refreshToken == null) {
            return ResponseEntity.badRequest().body("토큰이 포함되지 않은 요청");
        }

        TokenResponse response = userService.reissue(refreshToken);

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + response.getAccessToken());

        ResponseCookie cookie = ResponseCookie.from("refreshToken", response.getRefreshToken())
                .httpOnly(true)
                .secure(false) // 추후 HTTPS 적용 후 true로 변경
                .path("/") // 모든 주소에서 사용 가능
                .maxAge(14 * 24 * 60 * 60)
                .build();

        headers.add(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok()
                .headers(headers)
                .body("재발급 성공");
    }

    // 로그아웃 컨트롤러
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@CookieValue(value = "refreshToken", required = false) String refreshToken){

        // 쿠키가 없다면 잘못된 요청 혹은 로그아웃
        if (refreshToken == null) {
            return ResponseEntity.badRequest().body("이미 로그아웃 된 상태입니다");
        }

        // 서비스 로직 실행
        userService.logout(refreshToken);

        // 프론트엔드 쿠키 폐기(빈 껍데기 주기)
        ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(false) // 추후 HTTPS 사용시 true
                .path("/")
                .maxAge(0)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok()
                .headers(headers)
                .body("로그아웃 완료!");
    }
}
