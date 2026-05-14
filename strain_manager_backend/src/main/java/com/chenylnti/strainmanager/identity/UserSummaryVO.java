package com.chenylnti.strainmanager.identity;

import java.time.OffsetDateTime;
import java.util.List;

public record UserSummaryVO(
        String id,
        String username,
        String displayName,
        String status,
        List<String> roles,
        OffsetDateTime lastLoginAt,
        OffsetDateTime createdAt
) {
    public static UserSummaryVO from(User user, List<String> roles) {
        return new UserSummaryVO(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getStatus(),
                roles,
                user.getLastLoginAt(),
                user.getCreatedAt()
        );
    }
}
