package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.config.properties.RefreshTokenProperties;
import com.hogiabao7725.barofy.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final StringRedisTemplate redisTemplate;
    private final RefreshTokenProperties properties;

    @Override
    public String create(String payload) {
        String token = UUID.randomUUID().toString();
        String redisKey = properties.prefix() + token;
        redisTemplate.opsForValue().set(redisKey, payload, properties.expiration());
        return token;
    }

    @Override
    public Optional<String> getPayload(String token) {
        String redisKey = properties.prefix() + token;
        String payload = redisTemplate.opsForValue().get(redisKey);
        return Optional.ofNullable(payload);
    }

    @Override
    public void revoke(String token) {
        String redisKey = properties.prefix() + token;
        redisTemplate.delete(redisKey);
    }
}
