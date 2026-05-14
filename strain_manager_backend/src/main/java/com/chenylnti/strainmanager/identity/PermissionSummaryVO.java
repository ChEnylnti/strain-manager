package com.chenylnti.strainmanager.identity;

import java.time.OffsetDateTime;

public record PermissionSummaryVO(
        String code,
        String name,
        String module,
        String description,
        OffsetDateTime createdAt
) {
    public static PermissionSummaryVO from(Permission permission) {
        return new PermissionSummaryVO(
                permission.getCode(),
                permission.getName(),
                permission.getModule(),
                permission.getDescription(),
                permission.getCreatedAt()
        );
    }
}
