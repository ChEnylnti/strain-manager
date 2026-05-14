package com.chenylnti.strainmanager.stage;

import java.time.LocalDate;
import java.util.Map;

public record StageRecordRequest(
        String method,
        String description,
        String preservationId,
        LocalDate preservationDate,
        Map<String, Object> payload
) {
}
