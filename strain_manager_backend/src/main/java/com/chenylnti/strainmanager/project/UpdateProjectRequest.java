package com.chenylnti.strainmanager.project;

import jakarta.validation.constraints.NotBlank;

public record UpdateProjectRequest(
        @NotBlank(message = "项目名称不能为空")
        String name,
        String ownerUserId,
        Integer priority,
        String remark
) {
}
