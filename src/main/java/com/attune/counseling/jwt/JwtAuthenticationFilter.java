package com.attune.counseling.jwt;

import com.attune.counseling.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    // API 요청이 들어오면 요청을 가로채 먼저 확인한다

    private final JwtUtil jwtUtil;

    // 요청을 실행 전 토큰을 먼저 검사
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws IOException, ServletException {
        try {
            // 요청에서 토큰만 가져오기
            String jwt = parseJwt(request);

            // 토큰이 존재 하는지 && 위조된 토큰이 아닌지 검사
            if (jwt != null && jwtUtil.validateToken(jwt)) {
                // 토큰 내부의 pk를 추출
                Long userId = jwtUtil.getIdFromToken(jwt);

                // 스프링 시큐리티가 인지 가능한 Authentication으로 변환
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userId,
                        null,
                        Collections.emptyList()
                );

                // Securitycontext에 유저 정보를 저장
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            log.error("보안 컨텍스트에 사용자 인증 설정 불가");
        }

        // 컨트롤러로 요청 전다
        filterChain.doFilter(request, response);
    }


    // 클라이언트가 보낸 헤더에서 'Bearer ' 부분을 제거하고 토큰만 주는 메서드
    private String parseJwt(HttpServletRequest request) {
        String token = request.getHeader("Authorization");

        if(StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return null;
    }
}
