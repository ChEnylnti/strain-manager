package com.chenylnti.strainmanager.backup;

import com.chenylnti.strainmanager.auth.AuthenticatedUser;
import com.chenylnti.strainmanager.data.DataTransferService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BackupService {

    private final DataTransferService dataTransferService;
    private final BackupRecordMapper backupRecordMapper;
    private final ObjectMapper objectMapper;

    @Transactional
    public BackupRecordVO createBackup(Authentication authentication) {
        var now = OffsetDateTime.now();
        var userId = authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user
                ? user.id()
                : null;
        var fileName = "strain-backup-" + now.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".json";
        var backupDir = Path.of("data", "backups");
        var backupPath = backupDir.resolve(fileName);

        var record = new BackupRecord();
        record.setId(UUID.randomUUID().toString());
        record.setFileName(fileName);
        record.setFilePath(backupPath.toString());
        record.setStatus("preparing");
        record.setFileSize(0L);
        record.setCreatedBy(userId);
        record.setCreatedAt(now);
        backupRecordMapper.insert(record);

        try {
            Files.createDirectories(backupDir);
            var data = dataTransferService.exportData();
            var bytes = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(data);
            Files.write(backupPath, bytes);

            record.setStatus("success");
            record.setFileSize((long) bytes.length);
            record.setFinishedAt(OffsetDateTime.now());
            record.setMessage("备份创建成功");
            backupRecordMapper.updateById(record);
            return BackupRecordVO.from(record);
        } catch (Exception exception) {
            record.setStatus("failed");
            record.setFinishedAt(OffsetDateTime.now());
            record.setMessage(exception.getMessage());
            backupRecordMapper.updateById(record);
            return BackupRecordVO.from(record);
        }
    }

    public BackupRecord latestSuccess() {
        return backupRecordMapper.selectLatestSuccess();
    }
}
