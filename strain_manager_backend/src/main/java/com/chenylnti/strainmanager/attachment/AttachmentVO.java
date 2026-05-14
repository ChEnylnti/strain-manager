package com.chenylnti.strainmanager.attachment;

import java.time.OffsetDateTime;

public record AttachmentVO(
        String id,
        String projectId,
        Integer stageNo,
        String fileName,
        String originalName,
        String contentType,
        Long fileSize,
        OffsetDateTime uploadedAt
) {
    public static AttachmentVO from(Attachment attachment) {
        return new AttachmentVO(
                attachment.getId(),
                attachment.getProjectId(),
                attachment.getStageNo(),
                attachment.getFileName(),
                attachment.getOriginalName(),
                attachment.getContentType(),
                attachment.getFileSize(),
                attachment.getUploadedAt()
        );
    }
}
