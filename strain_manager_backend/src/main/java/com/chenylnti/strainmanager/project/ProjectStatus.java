package com.chenylnti.strainmanager.project;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ProjectStatus {
    active("active"),
    completed("completed"),
    archived("archived"),
    deferred("deferred");

    @EnumValue
    private final String value;

    ProjectStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
