package com.chenylnti.strainmanager.stats;

import java.util.List;

public record StatsOverviewVO(
        long projectTotal,
        long activeProjects,
        long completedProjects,
        long archivedProjects,
        long deferredProjects,
        long stageRecordTotal,
        long storageBoxTotal,
        long occupiedWells,
        long userTotal,
        List<StatusCountVO> projectStatusCounts,
        List<StageCountVO> stageCounts
) {
}
