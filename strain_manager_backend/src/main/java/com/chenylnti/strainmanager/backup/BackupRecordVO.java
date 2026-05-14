package com.chenylnti.strainmanager.backup;

import java.time.OffsetDateTime;

public record BackupRecordVO(
        String id,
        String fileName,
        String filePath,
        String status,
        Long fileSize,
        String createdBy,
        OffsetDateTime createdAt,
        OffsetDateTime finishedAt,
        String message
) {
    public static BackupRecordVO from(BackupRecord record) {
        return new BackupRecordVO(
                record.getId(),
                record.getFileName(),
                record.getFilePath(),
                record.getStatus(),
                record.getFileSize(),
                record.getCreatedBy(),
                record.getCreatedAt(),
                record.getFinishedAt(),
                record.getMessage()
        );
    }
}
