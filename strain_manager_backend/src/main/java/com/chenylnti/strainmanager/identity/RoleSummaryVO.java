package com.chenylnti.strainmanager.identity;

import java.time.OffsetDateTime;
import java.util.List;

public record RoleSummaryVO(
        String id,
        String code,
        String name,
        String description,
        Boolean system,
        List<String> permissions,
        OffsetDateTime createdAt
) {
    public static RoleSummaryVO from(Role role, List<String> permissions) {
        return new RoleSummaryVO(
                role.getId(),
                role.getCode(),
                role.getName(),
                role.getDescription(),
                role.getSystem(),
                permissions,
                role.getCreatedAt()
        );
    }
}
