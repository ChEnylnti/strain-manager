package com.chenylnti.strainmanager.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthSessionService {

    private static final String ACCESS_PREFIX = "strain:auth:access:";
    private static final String REFRESH_PREFIX = "strain:auth:refresh:";
    private static final Duration ACCESS_TTL = Duration.ofHours(2);
    private static final Duration REFRESH_TTL = Duration.ofDays(7);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public AuthTokens createSession(AuthenticatedUser user) {
        var accessToken = newToken();
        var refreshToken = newToken();
        var session = new AuthSessionRecord(user, accessToken, refreshToken);

        store(accessToken, session, ACCESS_TTL, ACCESS_PREFIX);
        store(refreshToken, session, REFRESH_TTL, REFRESH_PREFIX);

        return new AuthTokens(accessToken, refreshToken);
    }

    public AuthenticatedUser resolveAccessToken(String accessToken) {
        var session = read(accessKey(accessToken));
        return session == null ? null : session.user();
    }

    public void revokeAccessToken(String accessToken) {
        var session = read(accessKey(accessToken));

        if (session == null) {
            return;
        }

        redisTemplate.delete(accessKey(session.accessToken()));
        redisTemplate.delete(refreshKey(session.refreshToken()));
    }

    public long accessTokenExpiresInSeconds() {
        return ACCESS_TTL.toSeconds();
    }

    private void store(String token, AuthSessionRecord session, Duration ttl, String prefix) {
        try {
            redisTemplate.opsForValue().set(prefix + token, objectMapper.writeValueAsString(session), ttl);
        } catch (Exception exception) {
            throw new IllegalStateException("无法保存登录会话", exception);
        }
    }

    private AuthSessionRecord read(String key) {
        var raw = redisTemplate.opsForValue().get(key);

        if (raw == null || raw.isBlank()) {
            return null;
        }

        try {
            return objectMapper.readValue(raw, AuthSessionRecord.class);
        } catch (Exception exception) {
            return null;
        }
    }

    private String accessKey(String token) {
        return ACCESS_PREFIX + token;
    }

    private String refreshKey(String token) {
        return REFRESH_PREFIX + token;
    }

    private String newToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
