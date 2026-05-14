package com.chenylnti.strainmanager.project;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateProjectStageRequest(
        @NotNull
        @Min(1)
        @Max(7)
        Integer currentStage
) {
}
