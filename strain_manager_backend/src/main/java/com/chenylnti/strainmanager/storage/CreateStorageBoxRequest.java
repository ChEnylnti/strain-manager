package com.chenylnti.strainmanager.storage;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateStorageBoxRequest(
        @NotBlank String name,
        String type,
        @Min(1) @Max(26) Integer rowsCount,
        @Min(1) @Max(24) Integer colsCount,
        String description
) {
}
