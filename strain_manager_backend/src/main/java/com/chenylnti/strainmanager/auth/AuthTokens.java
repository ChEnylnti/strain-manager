package com.chenylnti.strainmanager.auth;

public record AuthTokens(
        String accessToken,
        String refreshToken
) {
}
