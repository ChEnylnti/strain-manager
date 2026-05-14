package com.chenylnti.strainmanager.storage;

import java.time.OffsetDateTime;

public record StorageWellVO(
        String id,
        String wellCode,
        String projectId,
        String projectName,
        Integer stageNo,
        String remark,
        OffsetDateTime placedAt
) {
    public static StorageWellVO from(StorageBoxWell well) {
        return new StorageWellVO(
                well.getId(),
                well.getWellCode(),
                well.getProjectId(),
                well.getProjectNameSnapshot(),
                well.getStageSnapshot(),
                well.getRemark(),
                well.getPlacedAt()
        );
    }
}
