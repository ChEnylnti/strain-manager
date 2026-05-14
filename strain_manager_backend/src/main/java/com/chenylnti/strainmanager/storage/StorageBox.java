package com.chenylnti.strainmanager.storage;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("storage_boxes")
public class StorageBox {

    @TableId(type = IdType.INPUT)
    private String id;
    private String name;
    private String type;
    @TableField("rows_count")
    private Integer rowsCount;
    @TableField("cols_count")
    private Integer colsCount;
    private String description;
    @TableField("sort_order")
    private Integer sortOrder;
    @TableField("created_by")
    private String createdBy;
    @TableField("created_at")
    private OffsetDateTime createdAt;
    @TableField("updated_at")
    private OffsetDateTime updatedAt;
    @TableField("deleted_at")
    private OffsetDateTime deletedAt;
}
