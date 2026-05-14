package com.chenylnti.strainmanager.auth;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        long expiresIn,
        AuthenticatedUser user
) {
}
