package com.chenylnti.strainmanager.attachment;

import com.chenylnti.strainmanager.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class AttachmentController {

    private final AttachmentService attachmentService;

    @GetMapping("/projects/{projectId}/attachments")
    @PreAuthorize("hasAuthority('project:view')")
    public ApiResponse<List<AttachmentVO>> list(
            @PathVariable String projectId,
            @RequestParam(required = false) Integer stageNo
    ) {
        return ApiResponse.ok(attachmentService.list(projectId, stageNo));
    }

    @PostMapping("/projects/{projectId}/stages/{stageNo}/attachments")
    @PreAuthorize("hasAuthority('attachment:manage')")
    public ApiResponse<AttachmentVO> upload(
            @PathVariable String projectId,
            @PathVariable Integer stageNo,
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) {
        return ApiResponse.ok(attachmentService.upload(projectId, stageNo, file, authentication));
    }

    @GetMapping("/attachments/{id}/download")
    @PreAuthorize("hasAuthority('project:view')")
    public ResponseEntity<Resource> download(@PathVariable String id) {
        var attachment = attachmentService.attachment(id);
        var resource = attachmentService.download(id);
        var disposition = ContentDisposition.attachment()
                .filename(attachment.getOriginalName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(resource);
    }
}
