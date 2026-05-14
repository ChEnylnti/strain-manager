package com.chenylnti.strainmanager.auth;

public record AuthSessionRecord(
        AuthenticatedUser user,
        String accessToken,
        String refreshToken
) {
}
