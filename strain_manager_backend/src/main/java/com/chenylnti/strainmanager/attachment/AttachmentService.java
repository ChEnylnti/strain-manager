package com.chenylnti.strainmanager.attachment;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chenylnti.strainmanager.auth.AuthenticatedUser;
import com.chenylnti.strainmanager.common.BusinessException;
import com.chenylnti.strainmanager.project.ProjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentMapper attachmentMapper;
    private final ProjectMapper projectMapper;
    private final FileStorageProperties storageProperties;

    public List<AttachmentVO> list(String projectId, Integer stageNo) {
        requireProject(projectId);
        return attachmentMapper.selectList(new LambdaQueryWrapper<Attachment>()
                        .eq(Attachment::getProjectId, projectId)
                        .eq(stageNo != null, Attachment::getStageNo, stageNo)
                        .isNull(Attachment::getDeletedAt)
                        .orderByDesc(Attachment::getUploadedAt))
                .stream()
                .map(AttachmentVO::from)
                .toList();
    }

    @Transactional
    public AttachmentVO upload(
            String projectId,
            Integer stageNo,
            MultipartFile file,
            Authentication authentication
    ) {
        requireProject(projectId);
        validateStageNo(stageNo);

        if (file.isEmpty()) {
            throw new BusinessException(40001, "上传文件不能为空");
        }

        try {
            var now = OffsetDateTime.now();
            var id = UUID.randomUUID().toString();
            var extension = extension(file.getOriginalFilename());
            var fileName = id + extension;
            var uploadDir = Path.of(storageProperties.uploadDir(), projectId, String.valueOf(stageNo));
            var target = uploadDir.resolve(fileName);
            Files.createDirectories(uploadDir);
            file.transferTo(target);

            var attachment = new Attachment();
            attachment.setId(id);
            attachment.setProjectId(projectId);
            attachment.setStageNo(stageNo);
            attachment.setFileName(fileName);
            attachment.setOriginalName(file.getOriginalFilename() == null ? fileName : file.getOriginalFilename());
            attachment.setFilePath(target.toString());
            attachment.setContentType(file.getContentType());
            attachment.setFileSize(file.getSize());
            attachment.setChecksum(DigestUtils.md5DigestAsHex(Files.readAllBytes(target)));
            attachment.setUploadedBy(currentUserId(authentication));
            attachment.setUploadedAt(now);
            attachmentMapper.insert(attachment);
            return AttachmentVO.from(attachment);
        } catch (Exception exception) {
            throw new BusinessException(50001, "文件保存失败：" + exception.getMessage());
        }
    }

    public Attachment attachment(String id) {
        var attachment = attachmentMapper.selectById(id);

        if (attachment == null || attachment.getDeletedAt() != null) {
            throw new BusinessException(40401, "附件不存在");
        }

        return attachment;
    }

    public Resource download(String id) {
        var attachment = attachment(id);
        var resource = new FileSystemResource(attachment.getFilePath());

        if (!resource.exists()) {
            throw new BusinessException(40401, "附件文件不存在");
        }

        return resource;
    }

    private void requireProject(String projectId) {
        var project = projectMapper.selectById(projectId);
        if (project == null || project.getDeletedAt() != null) {
            throw new BusinessException(40401, "项目不存在");
        }
    }

    private void validateStageNo(Integer stageNo) {
        if (stageNo == null || stageNo < 1 || stageNo > 7) {
            throw new BusinessException(40001, "阶段编号必须是 1 到 7");
        }
    }

    private String currentUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return user.id();
        }
        return null;
    }

    private String extension(String originalName) {
        if (originalName == null) {
            return "";
        }

        var index = originalName.lastIndexOf('.');
        return index >= 0 ? originalName.substring(index) : "";
    }
}
