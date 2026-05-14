package com.chenylnti.strainmanager.auth;

import java.util.List;

public record AuthenticatedUser(
        String id,
        String username,
        String displayName,
        List<String> roles,
        List<String> permissions
) {
}
