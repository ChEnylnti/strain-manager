package com.chenylnti.strainmanager.project;

import jakarta.validation.constraints.NotNull;

public record UpdateProjectStatusRequest(
        @NotNull
        ProjectStatus status
) {
}
