package com.chenylnti.strainmanager.project;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateProjectRequest(
        @NotBlank(message = "项目名称不能为空")
        String name,
        @Min(1)
        @Max(7)
        Integer currentStage,
        ProjectStatus status,
        String ownerUserId,
        Integer priority,
        String remark
) {
}
