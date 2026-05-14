package com.chenylnti.strainmanager.stage;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;

public record StageRecordVO(
        String id,
        String projectId,
        Integer stageNo,
        String method,
        String description,
        String preservationId,
        LocalDate preservationDate,
        Map<String, Object> payload,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static StageRecordVO from(ProjectStageRecord record) {
        if (record == null) {
            return null;
        }

        return new StageRecordVO(
                record.getId(),
                record.getProjectId(),
                record.getStageNo(),
                record.getMethod(),
                record.getDescription(),
                record.getPreservationId(),
                record.getPreservationDate(),
                record.getPayload(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }
}
