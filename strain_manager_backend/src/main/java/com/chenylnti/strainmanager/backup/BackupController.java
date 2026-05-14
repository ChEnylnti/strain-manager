package com.chenylnti.strainmanager.backup;

import com.chenylnti.strainmanager.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/backups")
public class BackupController {

    private final BackupService backupService;

    @PostMapping
    @PreAuthorize("hasAuthority('backup:export')")
    public ApiResponse<BackupRecordVO> create(Authentication authentication) {
        return ApiResponse.ok(backupService.createBackup(authentication));
    }
}
