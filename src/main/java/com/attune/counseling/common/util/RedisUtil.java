package com.attune.counseling.common.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final StringRedisTemplate redisTemplate;

    // TTL 설정
    public void setDataExpire(String key, String value, long durationMinutes) {
        redisTemplate.opsForValue().set(key, value, Duration.ofMinutes(durationMinutes));
    }

    // 밀리세컨드 단위로 TTL 설정
    public void setDataExpireWithMillis(String key, String value, long durationMillis) {
        redisTemplate.opsForValue().set(key, value, Duration.ofMillis(durationMillis));
    }

    // 데이터 가져오기
    public String getData(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    // 데이터 삭제
    public void deleteData(String key) {
        redisTemplate.delete(key);
    }
}
