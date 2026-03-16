package com.attune.counseling.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final StringRedisTemplate redisTemplate; // 문자를 다루는 템플릿

    // 데이터 저장(ex - 키: 이메일, 값: 인증번호, 만료시간: 3분)
    public void setDataExpire(String key, String value, long durationMinutes){
        Duration expireDuration = Duration.ofMinutes(durationMinutes); // 숫자로 들어온 분(Minute)를 스프링이 이해하기 쉬운 시간 객체로 변환
        redisTemplate.opsForValue().set(key, value, expireDuration); // 둘 다 key, value로 인증 정보를 저장한다는 의미이고 3분 뒤에는 레디스가 알아서 지운다는 뜻
    }

    // 토큰 저장용 로직 -> 밀리초 단위 지원
    public void setDataExpireWithMillis(String key, String value, long durationMillis){
        Duration expireDuration = Duration.ofMillis(durationMillis);
        redisTemplate.opsForValue().set(key, value, expireDuration);
    }

    // 데이터 조회
    public String getData(String key){
        return redisTemplate.opsForValue().get(key);
    }

    // 데이터 삭제
    public void deleteData(String key){
        redisTemplate.delete(key);
    }
}
