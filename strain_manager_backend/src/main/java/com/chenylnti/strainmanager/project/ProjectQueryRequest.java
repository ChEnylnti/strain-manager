package com.chenylnti.strainmanager.project;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record ProjectQueryRequest(
        String keyword,
        ProjectStatus status,
        @Min(1)
        @Max(7)
        Integer currentStage,
        @Min(1)
        Long page,
        @Min(1)
        @Max(200)
        Long size
) {
    public long safePage() {
        return page == null ? 1 : page;
    }

    public long safeSize() {
        return size == null ? 20 : size;
    }
}
