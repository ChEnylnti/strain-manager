package com.chenylnti.strainmanager.identity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("permissions")
public class Permission {

    @TableId(type = IdType.INPUT)
    private String id;
    private String code;
    private String name;
    private String module;
    private String description;
    @TableField("created_at")
    private OffsetDateTime createdAt;
}
