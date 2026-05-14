package com.chenylnti.strainmanager.project;

import java.time.OffsetDateTime;

public record ProjectVO(
        String id,
        String name,
        Integer currentStage,
        ProjectStatus status,
        String ownerUserId,
        Integer priority,
        String remark,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static ProjectVO from(Project project) {
        return new ProjectVO(
                project.getId(),
                project.getName(),
                project.getCurrentStage(),
                project.getStatus(),
                project.getOwnerUserId(),
                project.getPriority(),
                project.getRemark(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }
}
