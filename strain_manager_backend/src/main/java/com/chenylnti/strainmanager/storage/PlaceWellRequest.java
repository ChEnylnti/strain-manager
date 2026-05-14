package com.chenylnti.strainmanager.storage;

import jakarta.validation.constraints.NotBlank;

public record PlaceWellRequest(
        @NotBlank String projectId,
        String remark
) {
}
