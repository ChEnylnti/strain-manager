package com.chenylnti.strainmanager.system;

import java.time.OffsetDateTime;
import java.util.List;

public record SystemStatusVO(
        String backend,
        String database,
        String redis,
        String storage,
        String lastBackup,
        OffsetDateTime checkedAt,
        List<ComponentStatusVO> components
) {
}
