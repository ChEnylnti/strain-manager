package com.chenylnti.strainmanager.attachment;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("attachments")
public class Attachment {

    @TableId(type = IdType.INPUT)
    private String id;
    @TableField("project_id")
    private String projectId;
    @TableField("stage_no")
    private Integer stageNo;
    @TableField("file_name")
    private String fileName;
    @TableField("original_name")
    private String originalName;
    @TableField("file_path")
    private String filePath;
    @TableField("content_type")
    private String contentType;
    @TableField("file_size")
    private Long fileSize;
    private String checksum;
    @TableField("uploaded_by")
    private String uploadedBy;
    @TableField("uploaded_at")
    private OffsetDateTime uploadedAt;
    @TableField("deleted_at")
    private OffsetDateTime deletedAt;
}
