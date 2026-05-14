package com.chenylnti.strainmanager.identity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("roles")
public class Role {

    @TableId(type = IdType.INPUT)
    private String id;
    private String code;
    private String name;
    private String description;
    @TableField("is_system")
    private Boolean system;
    @TableField("created_at")
    private OffsetDateTime createdAt;
    @TableField("updated_at")
    private OffsetDateTime updatedAt;
}
