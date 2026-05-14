package com.chenylnti.strainmanager.backup;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("backup_records")
public class BackupRecord {

    @TableId(type = IdType.INPUT)
    private String id;
    @TableField("file_name")
    private String fileName;
    @TableField("file_path")
    private String filePath;
    private String status;
    @TableField("file_size")
    private Long fileSize;
    @TableField("created_by")
    private String createdBy;
    @TableField("created_at")
    private OffsetDateTime createdAt;
    @TableField("finished_at")
    private OffsetDateTime finishedAt;
    private String message;
}
