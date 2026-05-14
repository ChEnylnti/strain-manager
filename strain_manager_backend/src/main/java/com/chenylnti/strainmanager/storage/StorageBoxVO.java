package com.chenylnti.strainmanager.storage;

import java.time.OffsetDateTime;
import java.util.List;

public record StorageBoxVO(
        String id,
        String name,
        String type,
        Integer rowsCount,
        Integer colsCount,
        String description,
        Integer occupiedCount,
        OffsetDateTime createdAt,
        List<StorageWellVO> wells
) {
    public static StorageBoxVO from(StorageBox box, List<StorageWellVO> wells) {
        return new StorageBoxVO(
                box.getId(),
                box.getName(),
                box.getType(),
                box.getRowsCount(),
                box.getColsCount(),
                box.getDescription(),
                wells.size(),
                box.getCreatedAt(),
                wells
        );
    }
}
