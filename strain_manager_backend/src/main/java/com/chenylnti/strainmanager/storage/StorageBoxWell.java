package com.chenylnti.strainmanager.storage;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("storage_box_wells")
public class StorageBoxWell {

    @TableId(type = IdType.INPUT)
    private String id;
    @TableField("box_id")
    private String boxId;
    @TableField("well_code")
    private String wellCode;
    @TableField("project_id")
    private String projectId;
    @TableField("project_name_snapshot")
    private String projectNameSnapshot;
    @TableField("stage_snapshot")
    private Integer stageSnapshot;
    @TableField("placed_by")
    private String placedBy;
    @TableField("placed_at")
    private OffsetDateTime placedAt;
    private String remark;
}
