package com.chenylnti.strainmanager.project;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("projects")
public class Project {

    @TableId(type = IdType.INPUT)
    private String id;
    private String name;
    private Integer currentStage;
    private ProjectStatus status;
    private String originalFilePath;
    private String ownerUserId;
    private Integer priority;
    private String remark;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime completedAt;
    private OffsetDateTime archivedAt;
    private OffsetDateTime deletedAt;
}
