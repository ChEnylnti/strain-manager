package com.chenylnti.strainmanager.stage;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chenylnti.strainmanager.common.JsonbTypeHandler;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;

@Data
@TableName(value = "project_stage_records", autoResultMap = true)
public class ProjectStageRecord {

    @TableId(type = IdType.INPUT)
    private String id;
    private String projectId;
    private Integer stageNo;
    private String method;
    private String description;
    private String preservationId;
    private LocalDate preservationDate;
    @TableField(jdbcType = JdbcType.OTHER, typeHandler = JsonbTypeHandler.class)
    private Map<String, Object> payload;
    private String createdBy;
    private String updatedBy;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
